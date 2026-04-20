package com.example.oneuilauncher

import android.content.pm.ResolveInfo
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

sealed class LauncherItem {
    data class External(val resolveInfo: ResolveInfo) : LauncherItem()
    data class Internal(val name: String, val iconRes: Int, val type: InternalAppType) : LauncherItem()
}

enum class InternalAppType {
    PHONE, CAMERA, GALLERY, MUSIC, RECORDER, GAME, SETTINGS
}

class AppAdapter(
    private val apps: List<LauncherItem>,
    private val onAppClick: (LauncherItem) -> Unit
) : RecyclerView.Adapter<AppAdapter.AppViewHolder>() {

    class AppViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.icon)
        val label: TextView = itemView.findViewById(R.id.label)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_icon, parent, false)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val item = apps[position]
        val pm = holder.itemView.context.packageManager
        
        when (item) {
            is LauncherItem.External -> {
                holder.label.text = item.resolveInfo.loadLabel(pm)
                holder.icon.setImageDrawable(item.resolveInfo.loadIcon(pm))
            }
            is LauncherItem.Internal -> {
                holder.label.text = item.name
                holder.icon.setImageResource(item.iconRes)
                // Apply tint for internal apps to match theme if needed, or use colored icons
                holder.icon.imageTintList = null // Reset tint if any
            }
        }
        
        holder.itemView.setOnClickListener {
            onAppClick(item)
        }
    }

    override fun getItemCount(): Int = apps.size
}
