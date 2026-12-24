package com.deniscerri.ytdl.ui.more.terminal

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavArgument
import androidx.navigation.NavGraph
import androidx.navigation.NavType
import androidx.navigation.fragment.NavHostFragment
import com.deniscerri.ytdl.R
import com.deniscerri.ytdl.database.viewmodel.TerminalViewModel
import com.deniscerri.ytdl.ui.BaseActivity
import com.deniscerri.ytdl.util.FileUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.properties.Delegates


class TerminalActivity : BaseActivity() {
    lateinit var terminalViewModel: TerminalViewModel
    private lateinit var navHostFragment: NavHostFragment
    private lateinit var graph: NavGraph

    @SuppressLint("SetTextI18n")
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terminal)
        terminalViewModel = ViewModelProvider(this)[TerminalViewModel::class.java]
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        val action = intent.action
        val type = intent.type
        Log.e(TAG, "$action $type")
        var text: String? = null
        var shareIsFile = false
        if (action == Intent.ACTION_SEND && type != null) {
            Log.e(TAG, action)
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (sharedText != null) {
                text = sharedText
            } else {
                val uri = if (Build.VERSION.SDK_INT >= 33) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
                }
                if (uri?.scheme == "content") {
                    text = FileUtil.formatPath(uri.path ?: "")
                    shareIsFile = true
                }
            }
        }
        navHostFragment = supportFragmentManager.findFragmentById(R.id.frame_layout) as NavHostFragment
        graph = navHostFragment.navController.navInflater.inflate(R.navigation.terminal_graph)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                terminalViewModel.isBoundState.collect { isBound ->
                    if (isBound) {
                        val bundle = Bundle()
                        val count = terminalViewModel.sessionBinder?.getService()?.sessionList?.keys?.count() ?: 0
                        if (count == 0) {
                            bundle.putString("share", text ?: "")
                            bundle.putBoolean("share_is_file", shareIsFile)
                            graph.setStartDestination(R.id.terminalFragment)
                            graph.findNode(graph.startDestinationId)?.apply {
                                addArgument("share", NavArgument.Builder()
                                    .setType(NavType.StringType)
                                    .setDefaultValue(text ?: "")
                                    .build()
                                )
                                addArgument("share_is_file", NavArgument.Builder()
                                    .setType(NavType.BoolType)
                                    .setDefaultValue(false)
                                    .build()
                                )
                            }
                        }
                        navHostFragment.navController.setGraph(graph, bundle)
                    }
                }
            }
        }
    }

    companion object {
        private const val TAG = "TerminalActivity"
    }

    override fun onStart() {
        super.onStart()
        terminalViewModel.startAndBindService(this)
    }

    override fun onStop() {
        super.onStop()
        terminalViewModel.unbindService(this)
    }
}