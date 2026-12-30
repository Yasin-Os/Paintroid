/*
 * Paintroid: An image manipulation application for Android.
 * Copyright (C) 2010-2022 The Catrobat Team
 * (<http://developer.catrobat.org/credits>)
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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.catrobat.paintroid

import android.app.Activity
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.net.Uri
import android.os.Build
import android.os.Build.VERSION
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.webkit.MimeTypeMap
import android.widget.ImageButton
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.appcompat.widget.TooltipCompat
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.os.BundleCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.widget.ContentLoadingProgressBar
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yasin.mypainter.editor.EditorLaunchContract
import com.yasin.mypainter.util.CountingIdlingResource
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.catrobat.paintroid.colorpicker.ColorHistory
import org.catrobat.paintroid.command.CommandFactory
import org.catrobat.paintroid.command.CommandManager
import org.catrobat.paintroid.command.CommandManager.CommandListener
import org.catrobat.paintroid.command.implementation.AsyncCommandManager
import org.catrobat.paintroid.command.implementation.DefaultCommandFactory
import org.catrobat.paintroid.command.implementation.DefaultCommandManager
import org.catrobat.paintroid.command.implementation.LayerOpacityCommand
import org.catrobat.paintroid.command.serialization.CommandSerializer
import org.catrobat.paintroid.common.CommonFactory
import org.catrobat.paintroid.common.PAINTROID_PICTURE_NAME
import org.catrobat.paintroid.common.PAINTROID_PICTURE_PATH
import org.catrobat.paintroid.common.REQUEST_CODE_IMPORT_PNG
import org.catrobat.paintroid.common.REQUEST_CODE_LOAD_PICTURE
import org.catrobat.paintroid.contract.LayerContracts
import org.catrobat.paintroid.contract.MainActivityContracts
import org.catrobat.paintroid.contract.MainActivityContracts.MainView
import org.catrobat.paintroid.controller.DefaultToolController
import org.catrobat.paintroid.iotasks.OpenRasterFileFormatConversion
import org.catrobat.paintroid.listener.DrawerLayoutListener
import org.catrobat.paintroid.listener.PresenterColorPickedListener
import org.catrobat.paintroid.model.LayerModel
import org.catrobat.paintroid.model.MainActivityModel
import org.catrobat.paintroid.presenter.LayerPresenter
import org.catrobat.paintroid.presenter.MainActivityPresenter
import org.catrobat.paintroid.tools.ToolPaint
import org.catrobat.paintroid.tools.ToolReference
import org.catrobat.paintroid.tools.ToolType
import org.catrobat.paintroid.tools.Workspace
import org.catrobat.paintroid.tools.implementation.BaseToolWithShape
import org.catrobat.paintroid.tools.implementation.ClippingTool
import org.catrobat.paintroid.tools.implementation.DefaultContextCallback
import org.catrobat.paintroid.tools.implementation.DefaultToolFactory
import org.catrobat.paintroid.tools.implementation.DefaultToolPaint
import org.catrobat.paintroid.tools.implementation.DefaultToolReference
import org.catrobat.paintroid.tools.implementation.DefaultWorkspace
import org.catrobat.paintroid.tools.implementation.LineTool
import org.catrobat.paintroid.tools.implementation.TransformTool
import org.catrobat.paintroid.tools.options.ToolOptionsViewController
import org.catrobat.paintroid.ui.DrawingSurface
import org.catrobat.paintroid.ui.KeyboardListener
import org.catrobat.paintroid.ui.LayerAdapter
import org.catrobat.paintroid.ui.LayerNavigator
import org.catrobat.paintroid.ui.MainActivityInteractor
import org.catrobat.paintroid.ui.MainActivityNavigator
import org.catrobat.paintroid.ui.Perspective
import org.catrobat.paintroid.ui.dragndrop.DragAndDropListView
import org.catrobat.paintroid.ui.tools.DefaultToolOptionsViewController
import org.catrobat.paintroid.ui.viewholder.BottomBarViewHolder
import org.catrobat.paintroid.ui.viewholder.BottomNavigationViewHolder
import org.catrobat.paintroid.ui.viewholder.DrawerLayoutViewHolder
import org.catrobat.paintroid.ui.viewholder.LayerMenuViewHolder
import org.catrobat.paintroid.ui.viewholder.TopBarViewHolder
import org.catrobat.paintroid.ui.zoomwindow.DefaultZoomWindowController
import java.io.File
import java.util.Locale

private const val TEMP_IMAGE_COROUTINE_DELAY_MILLI_SEC = 1000
private const val MILLI_SEC_TO_SEC = 1000
private const val TEMP_IMAGE_SAVE_INTERVAL = 60
private const val TEMP_IMAGE_IDLE_INTERVAL = 2 * TEMP_IMAGE_COROUTINE_DELAY_MILLI_SEC

open class MainActivity : AppCompatActivity(), MainView, CommandListener {
    @VisibleForTesting
    lateinit var perspective: Perspective

    @VisibleForTesting
    lateinit var workspace: Workspace

    @VisibleForTesting
    lateinit var layerModel: LayerContracts.Model

    @VisibleForTesting
    lateinit var toolReference: ToolReference

    @VisibleForTesting
    lateinit var toolOptionsViewController: ToolOptionsViewController

    @VisibleForTesting
    lateinit var layerAdapter: LayerAdapter

    var idlingResource: CountingIdlingResource = CountingIdlingResource("MainIdleResource")

    @VisibleForTesting
    lateinit var zoomWindowController: DefaultZoomWindowController

    lateinit var commandManager: CommandManager
    lateinit var toolPaint: ToolPaint
    lateinit var bottomNavigationViewHolder: BottomNavigationViewHolder
    lateinit var model: MainActivityContracts.Model

    private lateinit var commandSerializer: CommandSerializer
    private lateinit var layerPresenter: LayerPresenter
    private lateinit var drawingSurface: DrawingSurface
    private lateinit var presenterMain: MainActivityContracts.Presenter
    private lateinit var drawerLayoutViewHolder: DrawerLayoutViewHolder
    private lateinit var keyboardListener: KeyboardListener
    private lateinit var appFragment: PaintroidApplicationFragment
    lateinit var defaultToolController: DefaultToolController
    private lateinit var commandFactory: CommandFactory
    private var deferredRequestPermissionsResult: Runnable? = null
    private lateinit var progressBar: ContentLoadingProgressBar

    @Volatile
    private var lastInteractionTime = System.currentTimeMillis()

    @Volatile
    private var minuteTemporaryCopiesCounter = 0

    @Volatile
    private var userInteraction = false
    private var isTemporaryFileSavingTest = false
    private var pendingPickerRequestCode: Int = REQUEST_CODE_IMPORT_PNG
    private var pendingOpenDocumentRequestCode: Int = REQUEST_CODE_LOAD_PICTURE
    private var isOpenedFromHome = false
    private var homeProjectId: String? = null
    private var homeProjectTitle: String? = null

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            presenterMain.handleActivityResult(
                pendingPickerRequestCode,
                Activity.RESULT_OK,
                Intent().setData(uri)
            )
        } else {
            presenterMain.handleActivityResult(
                pendingPickerRequestCode,
                Activity.RESULT_CANCELED,
                null
            )
        }
    }

    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        presenterMain.handleActivityResult(
            pendingOpenDocumentRequestCode,
            result.resultCode,
            result.data
        )
    }

    private val isRunningEspressoTests: Boolean by lazy {
        try {
            Class.forName("androidx.test.espresso.Espresso")
            true
        } catch (e: ClassNotFoundException) {
            Log.e(TAG, "Application is not in test mode.")
            false
        }
    }

    companion object {
        const val TAG = "MainActivity"
        private const val IS_FULLSCREEN_KEY = "isFullscreen"
        private const val IS_SAVED_KEY = "isSaved"
        private const val IS_OPENED_FROM_CATROID_KEY = "isOpenedFromCatroid"
        private const val IS_OPENED_FROM_FORMULA_EDITOR_IN_CATROID_KEY =
            "isOpenedFromFormulaEditorInCatroid"
        private const val SAVED_PICTURE_URI_KEY = "savedPictureUri"
        private const val CAMERA_IMAGE_URI_KEY = "cameraImageUri"
        private const val APP_FRAGMENT_KEY = "customActivityState"
    }

    override val presenter: MainActivityContracts.Presenter
        get() = presenterMain

    override val displayMetrics: DisplayMetrics
        get() = resources.displayMetrics

    override val isKeyboardShown: Boolean
        get() = keyboardListener.isSoftKeyboardVisible

    override val myContentResolver: ContentResolver
        get() = contentResolver

    override val finishing: Boolean
        get() = isFinishing

    fun launchPhotoPicker(requestCode: Int) {
        pendingPickerRequestCode = requestCode
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun launchOpenDocument(requestCode: Int) {
        pendingOpenDocumentRequestCode = requestCode
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(
                Intent.EXTRA_MIME_TYPES,
                arrayOf("image/*", "application/octet-stream", "application/zip")
            )
        }
        openDocumentLauncher.launch(intent)
    }

    override fun onResume() {
        super.onResume()
        deferredRequestPermissionsResult?.let { result ->
            val runnable: Runnable = result
            deferredRequestPermissionsResult = null
            runnable.run()
        }
    }

    @SuppressWarnings("TooGenericExceptionCaught")
    private fun handleIntent(receivedIntent: Intent): Boolean {
        var receivedUri = IntentCompat.getParcelableExtra(
            receivedIntent,
            Intent.EXTRA_STREAM,
            Uri::class.java
        )

        receivedUri = receivedUri ?: receivedIntent.data

        val mimeType: String? = if (receivedUri?.scheme == ContentResolver.SCHEME_CONTENT) {
            myContentResolver.getType(receivedUri)
        } else {
            val fileExtension = MimeTypeMap.getFileExtensionFromUrl(receivedUri?.toString())
            if (fileExtension.equals("ora", ignoreCase = true)) {
                "application/zip"
            } else {
                MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(fileExtension.lowercase(Locale.US))
            }
        }

        receivedUri ?: return true
        try {
            if (mimeType.equals("application/zip") || mimeType.equals("application/octet-stream") || mimeType.equals("image/openraster")) {
                OpenRasterFileFormatConversion.mainActivity = this
                OpenRasterFileFormatConversion.importOraFile(
                    myContentResolver,
                    receivedUri
                ).layerList?.let { layerList ->
                    commandManager.setInitialStateCommand(
                        commandFactory.createInitCommand(
                            layerList
                        )
                    )
                }
                val paint = Paint()
                val coordinate = PointF(0.0f, 0.0f)
                paint.color = Color.TRANSPARENT
                commandManager.addCommand(commandFactory.createPointCommand(paint, coordinate))
                commandManager.undo()
                commandManager.reset()
            } else {
                FileIO.filename = "image"
                FileIO.getBitmapFromUri(myContentResolver, receivedUri, applicationContext)
                    ?.let { receivedBitmap ->
                        commandManager.setInitialStateCommand(
                            commandFactory.createInitCommand(
                                receivedBitmap
                            )
                        )
                    }
            }
        } catch (e: Exception) {
            Log.e("Can not read", "Unable to retrieve Bitmap from Uri")
        }
        return true
    }

    private fun validateIntent(receivedIntent: Intent): Boolean {
        val receivedAction = receivedIntent.action
        val receivedType = receivedIntent.type

        return receivedAction == Intent.ACTION_EDIT || receivedAction != null && receivedType != null && (receivedAction == Intent.ACTION_SEND || receivedAction == Intent.ACTION_VIEW) && (
            receivedType.startsWith(
                "image/"
            ) || receivedType.startsWith("application/")
            )
    }

    @Suppress("DEPRECATION")
    private fun setupEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        val mainLayout = findViewById<View>(R.id.pocketpaint_main_layout)
        val layerNavView = findViewById<View>(R.id.pocketpaint_nav_view_layer)
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { view, windowInsets ->
            val bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            layerNavView?.let { nav ->
                val lp = nav.layoutParams as? ViewGroup.MarginLayoutParams
                if (lp != null) {
                    lp.topMargin = bars.top
                    lp.bottomMargin = bars.bottom
                    lp.rightMargin = bars.right
                    nav.layoutParams = lp
                }
            }
            windowInsets
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (supportFragmentManager.isStateSaved) {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    } else if (!supportFragmentManager.popBackStackImmediate()) {
                        presenterMain.onBackPressed()
                    }
                }
            }
        )
    }

    public override fun onCreate(savedInstanceState: Bundle?) {
        LanguageHelper.applySavedTheme(this)
        setTheme(R.style.PocketPaintTheme)
        super.onCreate(savedInstanceState)
        isOpenedFromHome = intent.getBooleanExtra(EditorLaunchContract.EXTRA_OPENED_FROM_HOME, false)
        homeProjectId = intent.getStringExtra(EditorLaunchContract.EXTRA_PROJECT_ID)
        homeProjectTitle = intent.getStringExtra(EditorLaunchContract.EXTRA_PROJECT_TITLE)
        getAppFragment()
        PaintroidApplication.cacheDir = cacheDir
        setContentView(R.layout.activity_pocketpaint_main)
        setupEdgeToEdge()
        setupBackNavigation()
        onCreateGlobals()
        onCreateMainView()
        onCreateLayerMenu()
        onCreateDrawingSurface()
        presenterMain.onCreateTool()
        OpenRasterFileFormatConversion.mainActivity = this

        val receivedIntent = intent
        isTemporaryFileSavingTest = intent.getBooleanExtra("isTemporaryFileSavingTest", false)
        when {
            validateIntent(receivedIntent) && savedInstanceState == null -> {
                if (handleIntent(receivedIntent)) {
                    commandManager.reset()
                }
                model.savedPictureUri = null
                model.cameraImageUri = null
                workspace.resetPerspective()
                presenterMain.initializeFromCleanState(null, null)
            }
            isOpenedFromHome && savedInstanceState == null -> {
                val projectFilePath = receivedIntent.getStringExtra(EditorLaunchContract.EXTRA_PROJECT_FILE)
                if (!projectFilePath.isNullOrBlank()) {
                    val file = File(projectFilePath)
                    if (file.exists()) {
                        val decoded = BitmapFactory.decodeFile(file.absolutePath)
                        if (decoded != null) {
                            val mutable = if (decoded.isMutable && decoded.config == Bitmap.Config.ARGB_8888) {
                                decoded
                            } else {
                                decoded.copy(Bitmap.Config.ARGB_8888, true).also { decoded.recycle() }
                            }
                            commandManager.setInitialStateCommand(commandFactory.createInitCommand(mutable))
                            commandManager.reset()
                        }
                    }
                }
                model.savedPictureUri = null
                model.cameraImageUri = null
                presenterMain.initializeFromCleanState(null, null)
                workspace.perspective.setBitmapDimensions(layerModel.width, layerModel.height)
                workspace.resetPerspective()
            }
            savedInstanceState == null -> {
                val intent = intent
                val picturePath = intent.getStringExtra(PAINTROID_PICTURE_PATH)
                val pictureName = intent.getStringExtra(PAINTROID_PICTURE_NAME)
                presenterMain.initializeFromCleanState(picturePath, pictureName)

                if (!model.isOpenedFromCatroid && presenterMain.checkForTemporaryFile() && (!isRunningEspressoTests || isTemporaryFileSavingTest)) {
                    val workspaceReturnValue = presenterMain.openTemporaryFile()
                    commandManager.loadCommandsCatrobatImage(workspaceReturnValue?.commandManagerModel)
                    model.colorHistory = workspaceReturnValue?.colorHistory ?: ColorHistory()
                    model.colorHistory.colors.lastOrNull()?.let {
                        toolReference.tool?.changePaintColor(it)
                        presenterMain.setBottomNavigationColor(it)
                    }
                }
                workspace.perspective.setBitmapDimensions(layerModel.width, layerModel.height)
            }
            else -> {
                val isFullscreen = savedInstanceState.getBoolean(IS_FULLSCREEN_KEY, false)
                val isSaved = savedInstanceState.getBoolean(IS_SAVED_KEY, false)
                val isOpenedFromCatroid = savedInstanceState.getBoolean(IS_OPENED_FROM_CATROID_KEY, false)
                val isOpenedFromFormulaEditorInCatroid = savedInstanceState.getBoolean(
                    IS_OPENED_FROM_FORMULA_EDITOR_IN_CATROID_KEY, false
                )
                val savedPictureUri = BundleCompat.getParcelable(
                    savedInstanceState,
                    SAVED_PICTURE_URI_KEY,
                    Uri::class.java
                )
                val cameraImageUri = BundleCompat.getParcelable(
                    savedInstanceState,
                    CAMERA_IMAGE_URI_KEY,
                    Uri::class.java
                )
                presenterMain.restoreState(
                    isFullscreen, isSaved, isOpenedFromCatroid, isOpenedFromFormulaEditorInCatroid,
                    savedPictureUri, cameraImageUri
                )
            }
        }

        commandManager.addCommandListener(this)
        lastInteractionTime = System.currentTimeMillis()
        if ((!isRunningEspressoTests || isTemporaryFileSavingTest) && !model.isOpenedFromCatroid) {
            startAutoSaveCoroutine()
        }
        presenterMain.finishInitialize()
    }

    override fun onPause() {
        super.onPause()
        persistHomeProjectSnapshot(async = true)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            presenterMain.saveNewTemporaryImage()
            persistHomeProjectSnapshot(async = true)
            minuteTemporaryCopiesCounter = 0
            userInteraction = false
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_pocketpaint_more_options, menu)
        presenterMain.removeMoreOptionsItems(menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.pocketpaint_options_export -> presenterMain.saveCopyClicked(true)
            R.id.pocketpaint_options_save_image -> presenterMain.saveImageClicked()
            R.id.pocketpaint_options_save_duplicate -> presenterMain.saveCopyClicked(false)
            R.id.pocketpaint_replace_image -> presenterMain.replaceImageClicked()
            R.id.pocketpaint_add_to_current_layer -> presenterMain.addImageToCurrentLayerClicked()
            R.id.pocketpaint_options_new_image -> presenterMain.newImageClicked()
            R.id.pocketpaint_options_discard_image -> presenterMain.discardImageClicked()
            R.id.pocketpaint_options_fullscreen_mode -> {
                perspective.mainActivity = this
                presenterMain.enterHideButtonsClicked()
            }
            R.id.pocketpaint_options_about -> presenterMain.showAboutClicked()
            R.id.pocketpaint_options_licences -> presenterMain.showLicencesClicked()
            R.id.pocketpaint_share_image_button -> presenterMain.shareImageClicked()
            R.id.pocketpaint_zoom_window_settings ->
                presenterMain.showZoomWindowSettingsClicked(
                    UserPreferences(getPreferences(MODE_PRIVATE))
                )
            R.id.pocketpaint_advanced_settings -> presenterMain.showAdvancedSettingsClicked()
            android.R.id.home -> {
                if (isOpenedFromHome) {
                    persistHomeProjectSnapshot(async = false)
                    finish()
                } else {
                    presenterMain.backToPocketCodeClicked()
                }
            }
            else -> return false
        }
        return true
    }

    private fun getAppFragment() {
        supportFragmentManager.findFragmentByTag(APP_FRAGMENT_KEY)?.let { fragment ->
            appFragment = fragment as PaintroidApplicationFragment
        }
        if (!this::appFragment.isInitialized) {
            appFragment = PaintroidApplicationFragment()
            supportFragmentManager.beginTransaction().add(appFragment, APP_FRAGMENT_KEY).commit()
        }
    }

    private fun onCreateGlobals() {
        val currentLayerModel = appFragment.layerModel ?: LayerModel()
        appFragment.layerModel = currentLayerModel
        layerModel = currentLayerModel

        commandFactory = DefaultCommandFactory()

        val currentCommandManager = appFragment.commandManager
        if (currentCommandManager == null) {
            val metrics = resources.displayMetrics
            val requestedW = intent.getIntExtra(EditorLaunchContract.EXTRA_CANVAS_WIDTH, 0)
            val requestedH = intent.getIntExtra(EditorLaunchContract.EXTRA_CANVAS_HEIGHT, 0)
            val initWidth = if (requestedW in EditorLaunchContract.MIN_CANVAS_PX..EditorLaunchContract.MAX_CANVAS_PX) {
                requestedW
            } else {
                metrics.widthPixels
            }
            val initHeight = if (requestedH in EditorLaunchContract.MIN_CANVAS_PX..EditorLaunchContract.MAX_CANVAS_PX) {
                requestedH
            } else {
                metrics.heightPixels
            }
            val synchronousCommandManager: CommandManager =
                DefaultCommandManager(CommonFactory(), layerModel)
            commandManager = AsyncCommandManager(synchronousCommandManager, layerModel)
            val initCommand = commandFactory.createInitCommand(initWidth, initHeight)
            commandManager.setInitialStateCommand(initCommand)
            commandManager.reset()
            appFragment.commandManager = commandManager
        } else {
            commandManager = currentCommandManager
        }

        val currentToolPaint = appFragment.toolPaint ?: DefaultToolPaint(applicationContext)
        appFragment.toolPaint = currentToolPaint
        toolPaint = currentToolPaint

        val currentTool = appFragment.currentTool ?: DefaultToolReference()
        appFragment.currentTool = currentTool
        toolReference = currentTool
    }

    private fun onCreateMainView() {
        val context: Context = this
        val drawerLayout = findViewById<DrawerLayout>(R.id.pocketpaint_drawer_layout)
        val topBarLayout = findViewById<ViewGroup>(R.id.pocketpaint_layout_top_bar)
        val bottomBarLayout = findViewById<View>(R.id.pocketpaint_main_bottom_bar)
        val bottomNavigationView = findViewById<View>(R.id.pocketpaint_main_bottom_navigation)
        toolOptionsViewController = DefaultToolOptionsViewController(this, idlingResource)
        drawerLayoutViewHolder = DrawerLayoutViewHolder(drawerLayout)
        val topBarViewHolder = TopBarViewHolder(topBarLayout)
        val bottomBarViewHolder = BottomBarViewHolder(bottomBarLayout)
        bottomNavigationViewHolder = BottomNavigationViewHolder(
            bottomNavigationView,
            resources.configuration.orientation,
            applicationContext
        )
        perspective = Perspective(layerModel.width, layerModel.height)
        val listener = DefaultWorkspace.Listener { drawingSurface.refreshDrawingSurface() }
        workspace = DefaultWorkspace(
            layerModel,
            perspective,
            listener,
        )
        model = MainActivityModel()
        commandSerializer = CommandSerializer(this, commandManager, model)
        zoomWindowController = DefaultZoomWindowController(
            this,
            layerModel,
            workspace,
            toolReference,
            UserPreferences(getPreferences(MODE_PRIVATE))
        )
        defaultToolController = DefaultToolController(
            toolReference,
            toolOptionsViewController,
            DefaultToolFactory(this),
            commandManager,
            workspace,
            idlingResource,
            toolPaint,
            DefaultContextCallback(context)
        )
        val preferences = UserPreferences(getPreferences(MODE_PRIVATE))
        val navigator = MainActivityNavigator(this, toolReference)
        presenterMain = MainActivityPresenter(
            this,
            this,
            model,
            workspace,
            MainActivityNavigator(this, toolReference),
            MainActivityInteractor(idlingResource),
            topBarViewHolder,
            bottomBarViewHolder,
            drawerLayoutViewHolder,
            bottomNavigationViewHolder,
            DefaultCommandFactory(),
            commandManager,
            defaultToolController,
            preferences,
            idlingResource,
            context,
            filesDir,
            commandSerializer
        )
        FileIO.navigator = navigator
        defaultToolController.setOnColorPickedListener(PresenterColorPickedListener(presenterMain))
        keyboardListener = KeyboardListener(drawerLayout)
        setTopBarListeners(topBarViewHolder)
        setBottomBarListeners(bottomBarViewHolder)
        setBottomNavigationListeners(bottomNavigationViewHolder)
        setActionBarToolTips(topBarViewHolder, context)
        progressBar = findViewById(R.id.pocketpaint_content_loading_progress_bar)
    }

    private fun onCreateLayerMenu() {
        setLayoutDirection()
        val layerLayout = findViewById<NavigationView>(R.id.pocketpaint_nav_view_layer)
        val drawerLayout = findViewById<DrawerLayout>(R.id.pocketpaint_drawer_layout)
        val layerListView = findViewById<DragAndDropListView>(R.id.pocketpaint_layer_side_nav_list)
        val layerMenuViewHolder = LayerMenuViewHolder(layerLayout)
        val layerNavigator = LayerNavigator(applicationContext)
        layerPresenter = LayerPresenter(
            layerModel, layerListView, layerMenuViewHolder,
            commandManager, DefaultCommandFactory(), layerNavigator
        )
        val layoutManager = LinearLayoutManager(applicationContext, RecyclerView.VERTICAL, false)
        layerListView.layoutManager = layoutManager
        layerListView.manager = layoutManager
        layerAdapter = LayerAdapter(layerPresenter, this)
        layerListView.setLayerAdapter(layerAdapter)
        presenterMain.setLayerAdapter(layerAdapter)
        layerPresenter.setAdapter(layerAdapter)
        layerListView.setPresenter(layerPresenter)
        layerListView.adapter = layerAdapter
        layerPresenter.refreshLayerMenuViewHolder()
        layerPresenter.disableVisibilityAndOpacityButtons()
        setLayerMenuListeners(layerMenuViewHolder)
        val drawerLayoutListener = DrawerLayoutListener(this, layerPresenter)
        drawerLayout.addDrawerListener(drawerLayoutListener)
    }

    private fun setLayoutDirection() {
        var visibilityBtn = findViewById<ImageButton>(R.id.pocketpaint_layer_side_nav_button_visibility)
        var layerNavigationView = findViewById<NavigationView>(R.id.pocketpaint_nav_view_layer)
        if (LanguageHelper.isCurrentLanguageRTL()) {
            visibilityBtn.setBackgroundResource(R.drawable.rounded_corner_top_rtl)
            layerNavigationView.setBackgroundResource(R.drawable.layer_nav_view_background_rtl)
        } else {
            visibilityBtn.setBackgroundResource(R.drawable.rounded_corner_top_ltr)
            layerNavigationView.setBackgroundResource(R.drawable.layer_nav_view_background_ltr)
        }
    }

    private fun onCreateDrawingSurface() {
        drawingSurface = findViewById(R.id.pocketpaint_drawing_surface_view)
        drawingSurface.setArguments(
            layerModel,
            perspective,
            toolReference,
            idlingResource,
            supportFragmentManager,
            toolOptionsViewController,
            drawerLayoutViewHolder,
            zoomWindowController,
            UserPreferences(getPreferences(MODE_PRIVATE))
        )
        layerPresenter.setDrawingSurface(drawingSurface)
        appFragment.perspective = perspective
        layerPresenter.setDefaultToolController(defaultToolController)
        layerPresenter.setBottomNavigationViewHolder(bottomNavigationViewHolder)
    }

    private fun setLayerMenuListeners(layerMenuViewHolder: LayerMenuViewHolder) {
        layerMenuViewHolder.layerAddButton.setOnClickListener { layerPresenter.addLayer() }
        layerMenuViewHolder.layerDeleteButton.setOnClickListener { layerPresenter.removeLayer() }
    }

    private fun setActionBarToolTips(topBar: TopBarViewHolder, context: Context) {
        TooltipCompat.setTooltipText(topBar.undoButton, context.getString(R.string.button_undo))
        TooltipCompat.setTooltipText(topBar.redoButton, context.getString(R.string.button_redo))
    }

    private fun mirrorUndoAndRedoButtonsForRtlLanguage() {
        val undoButton: ImageButton = findViewById(R.id.pocketpaint_btn_top_undo)
        val undoDrawable = ContextCompat.getDrawable(this, R.drawable.ic_pocketpaint_undo)

        val redoButton: ImageButton = findViewById(R.id.pocketpaint_btn_top_redo)
        val redoDrawable = ContextCompat.getDrawable(this, R.drawable.ic_pocketpaint_redo)

        undoDrawable?.let {
            it.isAutoMirrored = true
            undoButton.setImageDrawable(it)
        }

        redoDrawable?.let {
            it.isAutoMirrored = true
            redoButton.setImageDrawable(it)
        }
    }

    private fun setTopBarListeners(topBar: TopBarViewHolder) {
        topBar.undoButton.setOnClickListener { presenterMain.undoClicked() }
        topBar.redoButton.setOnClickListener { presenterMain.redoClicked() }

        if (LanguageHelper.isCurrentLanguageRTL()) {
            mirrorUndoAndRedoButtonsForRtlLanguage()
        }

        topBar.checkmarkButton.setOnClickListener {
            idlingResource.increment()
            if (toolReference.tool?.toolType?.name.equals(ToolType.TRANSFORM.name)) {
                (toolReference.tool as TransformTool).checkMarkClicked = true
                val tool = toolReference.tool as BaseToolWithShape?
                tool?.onClickOnButton()
            } else if (toolReference.tool?.toolType?.name.equals(ToolType.CLIP.name)) {
                val tool = toolReference.tool as ClippingTool?
                tool?.onClickOnButton()
            } else {
                val tool = toolReference.tool as BaseToolWithShape?
                tool?.onClickOnButton()
            }
            idlingResource.decrement()
        }
        topBar.plusButton.setOnClickListener {
            val tool = toolReference.tool as LineTool
            tool.onClickOnPlus()
        }
        LineTool.topBarViewHolder = topBar
    }

    private fun setBottomBarListeners(viewHolder: BottomBarViewHolder) {
        val toolTypes = ToolType.values()
        for (type in toolTypes) {
            val toolButton = viewHolder.layout.findViewById<View>(type.toolButtonID) ?: continue
            toolButton.setOnClickListener { presenterMain.toolClicked(type) }
        }
    }

    private fun setBottomNavigationListeners(viewHolder: BottomNavigationViewHolder) {
        viewHolder.bottomNavigationView.setOnNavigationItemSelectedListener(
            BottomNavigationView.OnNavigationItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.action_tools -> presenterMain.actionToolsClicked()
                    R.id.action_current_tool -> presenterMain.actionCurrentToolClicked()
                    R.id.action_color_picker -> presenterMain.showColorPickerClicked()
                    R.id.action_layers -> presenterMain.showLayerMenuClicked()
                    else -> return@OnNavigationItemSelectedListener false
                }
                true
            }
        )
    }

    override fun initializeActionBar(isOpenedFromCatroid: Boolean) {
        val toolbar = findViewById<Toolbar>(R.id.pocketpaint_toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(!isOpenedFromCatroid)
            setDisplayHomeAsUpEnabled(isOpenedFromCatroid || isOpenedFromHome)
            setHomeButtonEnabled(true)
            setDisplayShowHomeEnabled(false)
            if (isOpenedFromHome && !homeProjectTitle.isNullOrBlank()) {
                title = homeProjectTitle
            }
        }
    }

    private fun persistHomeProjectSnapshot(async: Boolean) {
        val projectId = homeProjectId ?: return
        if (!this::workspace.isInitialized) return
        val mergedBitmap = runCatching { workspace.bitmapOfAllLayers }.getOrNull() ?: return
        val safeCopy = runCatching { mergedBitmap.copy(Bitmap.Config.ARGB_8888, false) }.getOrNull() ?: return
        val projectTitle = homeProjectTitle ?: getString(R.string.pocketpaint_app_name)
        val appContext = applicationContext
        if (async) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    EditorLaunchContract.persistProjectSnapshot(appContext, projectId, projectTitle, safeCopy)
                } finally {
                    safeCopy.recycle()
                }
            }
        } else {
            try {
                EditorLaunchContract.persistProjectSnapshot(appContext, projectId, projectTitle, safeCopy)
            } finally {
                safeCopy.recycle()
            }
        }
    }

    override fun commandPostExecute() {
        if (!finishing) {
            if (commandManager.lastExecutedCommand !is LayerOpacityCommand) {
                layerPresenter.invalidate()
            }
            presenterMain.onCommandPostExecute()
        }
    }

    override fun onDestroy() {
        commandManager.removeCommandListener(this)
        if (isOpenedFromHome) {
            persistHomeProjectSnapshot(async = false)
        } else {
            presenterMain.saveNewTemporaryImage()
        }
        if (finishing) {
            commandManager.shutdown()
            appFragment.currentTool = null
            appFragment.commandManager = null
            appFragment.layerModel = null
        }
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        with(outState) {
            putBoolean(IS_FULLSCREEN_KEY, model.isFullscreen)
            putBoolean(IS_SAVED_KEY, model.isSaved)
            putBoolean(IS_OPENED_FROM_CATROID_KEY, model.isOpenedFromCatroid)
            putBoolean(
                IS_OPENED_FROM_FORMULA_EDITOR_IN_CATROID_KEY,
                model.isOpenedFromFormulaEditorInCatroid
            )
            putParcelable(SAVED_PICTURE_URI_KEY, model.savedPictureUri)
            putParcelable(CAMERA_IMAGE_URI_KEY, model.cameraImageUri)
        }
    }

    @Suppress("DEPRECATION")
    public override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        presenterMain.handleActivityResult(requestCode, resultCode, data)
    }

    @Suppress("DEPRECATION")
    override fun superHandleActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        if (VERSION.SDK_INT == Build.VERSION_CODES.M) {
            deferredRequestPermissionsResult = Runnable {
                presenterMain.handleRequestPermissionsResult(
                    requestCode,
                    permissions,
                    grantResults
                )
            }
        } else {
            presenterMain.handleRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    override fun superHandleRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun refreshDrawingSurface() {
        drawingSurface.refreshDrawingSurface()
    }

    override fun enterHideButtons() {
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun exitHideButtons() {
        WindowInsetsControllerCompat(window, window.decorView)
            .show(WindowInsetsCompat.Type.systemBars())
    }

    override fun getUriFromFile(file: File): Uri = Uri.fromFile(file)

    override fun hideKeyboard() {
        val inputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager?
        if (inputMethodManager != null) {
            val rootView = window.decorView.rootView
            inputMethodManager.hideSoftInputFromWindow(rootView.windowToken, 0)
        }
    }

    override fun showContentLoadingProgressBar() {
        progressBar.show()
    }

    override fun hideContentLoadingProgressBar() {
        progressBar.hide()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        lastInteractionTime = System.currentTimeMillis()
        userInteraction = true
    }

    @Synchronized
    private fun addToMinuteTemporaryCopiesCounter(seconds: Int) {
        this.minuteTemporaryCopiesCounter += seconds
    }

    private fun startAutoSaveCoroutine() {
        CoroutineScope(Dispatchers.Default).launch {
            while (true) {
                delay(TEMP_IMAGE_COROUTINE_DELAY_MILLI_SEC.toLong())
                addToMinuteTemporaryCopiesCounter(TEMP_IMAGE_COROUTINE_DELAY_MILLI_SEC / MILLI_SEC_TO_SEC)
                if ((System.currentTimeMillis() - lastInteractionTime >= TEMP_IMAGE_IDLE_INTERVAL || minuteTemporaryCopiesCounter >= TEMP_IMAGE_SAVE_INTERVAL) && userInteraction) {
                    presenterMain.saveNewTemporaryImage()
                    minuteTemporaryCopiesCounter = 0
                    userInteraction = false
                }
            }
        }
    }

    fun getVersionName(): String = runCatching {
        val pm = packageManager
        val pkgInfo = if (Build.VERSION.SDK_INT >= 33) {
            pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(packageName, 0)
        }
        pkgInfo.versionName ?: ""
    }.getOrDefault("")
}
