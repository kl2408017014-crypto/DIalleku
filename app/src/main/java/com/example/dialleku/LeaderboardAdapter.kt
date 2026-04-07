package com.example.dialleku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.dialleku.R

class LeaderboardAdapter(
    private val items: List<LeaderboardUser>,
    private val currentUid: String?,
    private val startRank: Int = 4 // Default to 4 because we usually show top 3 in podium
) : RecyclerView.Adapter<LeaderboardAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvRankNumber: TextView = v.findViewById(R.id.tvRankNumber)
        val tvRankEmail: TextView = v.findViewById(R.id.tvRankEmail)
        val tvLevelInfo: TextView = v.findViewById(R.id.tvLevelInfo)
        val tvTotalXP: TextView = v.findViewById(R.id.tvTotalXP)
        val imgAvatar: ImageView = v.findViewById(R.id.imgAvatar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.activity_item_leaderboard, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val user = items[position]
        val rank = position + startRank // ✅ Start rank from 4 onwards

        holder.tvRankNumber.text = rank.toString()

        val displayName = user.email.substringBefore("@")
        val youTag = if (currentUid != null && user.uid == currentUid) " (You)" else ""
        holder.tvRankEmail.text = "$displayName$youTag"

        holder.tvLevelInfo.text = "Level ${user.level}"
        holder.tvTotalXP.text = "${user.xp} XP"

        if (!user.photoUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(user.photoUrl)
                .placeholder(android.R.drawable.ic_menu_myplaces)
                .circleCrop()
                .into(holder.imgAvatar)
        } else {
            holder.imgAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
        }
    }
}
