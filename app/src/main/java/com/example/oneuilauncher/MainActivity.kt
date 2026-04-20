package com.example.oneuilauncher

import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.oneuilauncher.apps.*
import com.example.oneuilauncher.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var appAdapter: AppAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAppGrid()
    }

    private fun setupAppGrid() {
        // Reduced span count for more spacing (3 instead of 4)
        binding.appGrid.layoutManager = GridLayoutManager(this, 3)
        
        val allApps = mutableListOf<LauncherItem>()
        
        // Add Internal Apps
        allApps.add(LauncherItem.Internal(getString(R.string.app_phone), android.R.drawable.sym_action_call, InternalAppType.PHONE))
        allApps.add(LauncherItem.Internal(getString(R.string.app_camera), android.R.drawable.ic_menu_camera, InternalAppType.CAMERA))
        allApps.add(LauncherItem.Internal(getString(R.string.app_gallery), android.R.drawable.ic_menu_gallery, InternalAppType.GALLERY))
        allApps.add(LauncherItem.Internal(getString(R.string.app_music), android.R.drawable.ic_media_play, InternalAppType.MUSIC))
        allApps.add(LauncherItem.Internal(getString(R.string.app_recorder), android.R.drawable.ic_btn_speak_now, InternalAppType.RECORDER))
        allApps.add(LauncherItem.Internal(getString(R.string.app_games), android.R.drawable.ic_menu_myplaces, InternalAppType.GAME))
        allApps.add(LauncherItem.Internal(getString(R.string.app_settings), android.R.drawable.ic_menu_preferences, InternalAppType.SETTINGS))

        // Add External Apps (Filtered)
        val installedApps = getInstalledApps()
        val allowedApps = listOf("spotify", "chrome", "message", "whatsapp") // Keywords to match
        val excludedApps = listOf("home", "sticker maker", "one ui launcher") // Explicitly exclude these
        
        for (app in installedApps) {
            val packageName = app.activityInfo.packageName.lowercase()
            val label = app.loadLabel(packageManager).toString().lowercase()
            
            val isAllowed = allowedApps.any { keyword -> 
                packageName.contains(keyword) || label.contains(keyword)
            }
            
            val isExcluded = excludedApps.any { keyword ->
                packageName.contains(keyword) || label.contains(keyword)
            }

            if (isAllowed && !isExcluded && packageName != this.packageName) {
                allApps.add(LauncherItem.External(app))
            }
        }

        appAdapter = AppAdapter(allApps) { item ->
            when (item) {
                is LauncherItem.External -> launchExternalApp(item.resolveInfo)
                is LauncherItem.Internal -> openInternalApp(item.type)
            }
        }
        binding.appGrid.adapter = appAdapter
    }

    private fun openInternalApp(type: InternalAppType) {
        val fragment: Fragment = when (type) {
            InternalAppType.PHONE -> PhoneFragment()
            InternalAppType.CAMERA -> CameraFragment()
            InternalAppType.GALLERY -> GalleryFragment()
            InternalAppType.MUSIC -> MusicFragment()
            InternalAppType.RECORDER -> RecorderFragment()
            InternalAppType.GAME -> GameMenuFragment()
            InternalAppType.SETTINGS -> SettingsFragment()
            else -> return
        }
        
        binding.fragmentContainer.visibility = View.VISIBLE
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun getInstalledApps(): List<ResolveInfo> {
        val mainIntent = Intent(Intent.ACTION_MAIN, null)
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(mainIntent, 0)
    }

    private fun launchExternalApp(resolveInfo: ResolveInfo) {
        val activityInfo = resolveInfo.activityInfo
        val componentName = android.content.ComponentName(activityInfo.applicationInfo.packageName, activityInfo.name)
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        intent.component = componentName
        startActivity(intent)
    }

    override fun onBackPressed() {
        if (binding.fragmentContainer.visibility == View.VISIBLE) {
            binding.fragmentContainer.visibility = View.GONE
            supportFragmentManager.popBackStack()
        } else {
            // Do nothing on Home screen
        }
    }
}
