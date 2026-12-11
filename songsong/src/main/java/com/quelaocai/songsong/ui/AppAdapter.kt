package com.quelaocai.songsong.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quelaocai.songsong.data.InstalledApp
import com.quelaocai.songsong.databinding.ItemAppBinding

class AppAdapter(private val onPick: (InstalledApp) -> Unit) :
    RecyclerView.Adapter<AppAdapter.VH>() {

    private var all: List<InstalledApp> = emptyList()
    private var shown: List<InstalledApp> = emptyList()

    fun submit(list: List<InstalledApp>) {
        all = list
        shown = list
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        val q = query.trim().lowercase()
        shown = if (q.isEmpty()) all else all.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
        notifyDataSetChanged()
    }

    class VH(val b: ItemAppBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = shown.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val app = shown[position]
        holder.b.icon.setImageDrawable(app.icon)
        holder.b.label.text = app.label
        holder.b.pkg.text = app.packageName
        holder.itemView.setOnClickListener { onPick(app) }
    }
}
