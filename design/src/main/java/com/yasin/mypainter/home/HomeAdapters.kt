/*
 * My Painter: A graphic design and image manipulation application for Android.
 * Copyright (C) 2026 Yasin Adnan
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.yasin.mypainter.home

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.text.format.DateUtils
import android.util.LruCache
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.yasin.mypainter.design.R
import com.yasin.mypainter.inspiration.InspirationSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

internal class PresetAdapter(
    private val items: List<CanvasPreset>,
    private val onClick: (CanvasPreset) -> Unit
) : RecyclerView.Adapter<PresetAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ratioBox: View = view.findViewById(R.id.mypainter_preset_ratio_box)
        val title: TextView = view.findViewById(R.id.mypainter_preset_title)
        val dims: TextView = view.findViewById(R.id.mypainter_preset_dims)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mypainter_preset, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        val density = ctx.resources.displayMetrics.density
        holder.title.text = ctx.getString(item.labelRes)
        holder.dims.text = if (item.isCustom) {
            ctx.getString(R.string.mypainter_preset_custom_sub)
        } else {
            item.dimensionsLabel()
        }

        val maxBoxPx = (30f * density).roundToInt()
        val (boxW, boxH) = if (item.isCustom || item.width <= 0 || item.height <= 0) {
            (26f * density).roundToInt() to (26f * density).roundToInt()
        } else {
            val scale = maxBoxPx.toFloat() / max(item.width, item.height).toFloat()
            val w = (item.width * scale).roundToInt().coerceAtLeast((12f * density).roundToInt())
            val h = (item.height * scale).roundToInt().coerceAtLeast((12f * density).roundToInt())
            w to h
        }
        val lp = holder.ratioBox.layoutParams
        lp.width = boxW
        lp.height = boxH
        holder.ratioBox.layoutParams = lp

        holder.itemView.setOnClickListener { onClick(item) }
    }
}

internal class TemplateAdapter(
    private val scope: CoroutineScope,
    private val useBengali: Boolean,
    private val gridMode: Boolean,
    private val onClick: (StarterTemplate) -> Unit
) : RecyclerView.Adapter<TemplateAdapter.VH>() {

    private var items: List<StarterTemplate> = emptyList()

    fun submitList(newItems: List<StarterTemplate>) {
        items = newItems
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val thumb: ImageView = view.findViewById(R.id.mypainter_template_thumb)
        val title: TextView = view.findViewById(R.id.mypainter_template_title)
        val meta: TextView = view.findViewById(R.id.mypainter_template_meta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mypainter_template, parent, false)
        if (gridMode) {
            val lp = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            val m = (6 * parent.resources.displayMetrics.density).roundToInt()
            lp.setMargins(m, m, m, m)
            view.layoutParams = lp
        }
        return VH(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val tpl = items[position]
        val ctx = holder.itemView.context
        holder.title.text = ctx.getString(tpl.titleRes)
        holder.meta.text = tpl.dimensionsLabel()
        holder.itemView.setOnClickListener { onClick(tpl) }

        val cacheKey = "${tpl.id}_${if (useBengali) "bn" else "en"}"
        holder.thumb.tag = cacheKey
        val cached = thumbCache.get(cacheKey)
        if (cached != null && !cached.isRecycled) {
            holder.thumb.setImageBitmap(cached)
        } else {
            holder.thumb.setImageDrawable(null)
            scope.launch(Dispatchers.Default) {
                val aspect = tpl.height.toFloat() / tpl.width.toFloat()
                val tw = 280
                val th = (tw * aspect).roundToInt().coerceIn(140, 380)
                val bmp = TemplateBitmapRenderer.render(tpl, useBengali, tw, th)
                thumbCache.put(cacheKey, bmp)
                withContext(Dispatchers.Main) {
                    if (holder.thumb.tag == cacheKey) {
                        holder.thumb.setImageBitmap(bmp)
                    }
                }
            }
        }
    }

    companion object {
        private val thumbCache = LruCache<String, Bitmap>(16)
    }
}

internal class RecentDesignAdapter(
    private val store: RecentDesignStore,
    private val scope: CoroutineScope,
    private val onOpen: (RecentDesign) -> Unit,
    private val onMore: (RecentDesign, View) -> Unit
) : RecyclerView.Adapter<RecentDesignAdapter.VH>() {

    private var items: List<RecentDesign> = emptyList()

    fun submitList(newItems: List<RecentDesign>) {
        items = newItems
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val thumb: ImageView = view.findViewById(R.id.mypainter_recent_thumb)
        val title: TextView = view.findViewById(R.id.mypainter_recent_title)
        val meta: TextView = view.findViewById(R.id.mypainter_recent_meta)
        val moreBtn: ImageButton = view.findViewById(R.id.mypainter_recent_more)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mypainter_recent, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        val relativeTime = if (item.updatedAt > 0L) {
            DateUtils.getRelativeTimeSpanString(
                item.updatedAt,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            )
        } else {
            ""
        }
        holder.meta.text = if (relativeTime.isNotEmpty()) {
            "${item.dimensionsLabel()} · $relativeTime"
        } else {
            item.dimensionsLabel()
        }

        val tag = "${item.id}_${item.updatedAt}"
        holder.thumb.tag = tag
        holder.thumb.setImageDrawable(null)
        val thumbFile: File = store.getThumbFile(item).takeIf { it.exists() }
            ?: store.getImageFile(item)
        if (thumbFile.exists()) {
            scope.launch(Dispatchers.IO) {
                val bmp = decodeSampled(thumbFile, 360)
                withContext(Dispatchers.Main) {
                    if (holder.thumb.tag == tag && bmp != null) {
                        holder.thumb.setImageBitmap(bmp)
                    }
                }
            }
        }

        holder.itemView.setOnClickListener { onOpen(item) }
        holder.moreBtn.setOnClickListener { anchor -> onMore(item, anchor) }
    }

    private fun decodeSampled(file: File, maxSize: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val maxDim = max(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sample = 1
            while (maxDim / sample > maxSize) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }
}

internal class InspirationAdapter(
    private val items: List<InspirationSource>,
    private val onClick: (InspirationSource) -> Unit
) : RecyclerView.Adapter<InspirationAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.mypainter_insp_card)
        val badge: TextView = view.findViewById(R.id.mypainter_insp_badge)
        val title: TextView = view.findViewById(R.id.mypainter_insp_title)
        val subtitle: TextView = view.findViewById(R.id.mypainter_insp_subtitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mypainter_inspiration, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        holder.card.setCardBackgroundColor(item.cardColor)
        holder.badge.text = item.badgeLabel
        holder.title.text = ctx.getString(item.titleRes)
        holder.subtitle.text = ctx.getString(item.subtitleRes)
        holder.itemView.setOnClickListener { onClick(item) }
    }
}
