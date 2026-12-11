package com.quelaocai.songsong.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quelaocai.songsong.R
import com.quelaocai.songsong.data.CloneRecord
import com.quelaocai.songsong.data.InstalledApps
import com.quelaocai.songsong.databinding.ItemCloneBinding

class CloneAdapter(
    private val onClick: (CloneRecord) -> Unit,
    private val onLongClick: (CloneRecord, android.view.View) -> Unit,
) : RecyclerView.Adapter<CloneAdapter.VH>() {

    private var items: List<CloneRecord> = emptyList()

    fun submit(list: List<CloneRecord>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(val b: ItemCloneBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemCloneBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = items[position]
        val ctx = holder.itemView.context
        holder.b.icon.setImageDrawable(
            InstalledApps.icon(ctx, r.packageName) ?: ctx.getDrawable(R.mipmap.ic_launcher)
        )
        holder.b.label.text = r.label
        holder.b.badge.text = (r.userId + 2).toString()
        holder.itemView.setOnClickListener { onClick(r) }
        holder.itemView.setOnLongClickListener { onLongClick(r, it); true }
    }
}
