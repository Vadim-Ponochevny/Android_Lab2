package com.example.android_lab2.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.android_lab2.data.model.Person
import com.example.android_lab2.databinding.CharacterItemBinding

private const val HUMAN_CHARACTER = 0
private const val ALIEN_CHARACTER = 1
private const val OTHER_CHARACTER = 2


class CharacterAdapter(
): ListAdapter<Person, RecyclerView.ViewHolder>(CharacterDiffCallBack()) {

    inner class HumanViewHolder(
        val binding: CharacterItemBinding
    ) : RecyclerView.ViewHolder (binding.root) {
        fun bind(item: Person) {
            Glide
                .with(binding.root.context)
                .load(item.image)
                .into(binding.ivAvatar)
        }
    }

    inner class AlienViewHolder(
        val binding: CharacterItemBinding
    ) : RecyclerView.ViewHolder (binding.root) {
        fun bind(item: Person) {
            binding.tvName.text = item.name.toString()
        }
    }

    inner class OtherViewHolder(
        val binding: CharacterItemBinding
    ) : RecyclerView.ViewHolder (binding.root) {
        fun bind(item: Person) {
            binding.tvType.text = item.species.toString()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = CharacterItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return if (viewType == HUMAN_CHARACTER) {
            HumanViewHolder(binding)
        } else if (viewType == ALIEN_CHARACTER) {
            AlienViewHolder(binding)
        } else {
            OtherViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (getItemViewType(position) == HUMAN_CHARACTER) {
            (holder as HumanViewHolder).bind(getItem(position))
        } else if (getItemViewType(position) == ALIEN_CHARACTER) {
            (holder as AlienViewHolder).bind(getItem(position))
        } else {
            (holder as OtherViewHolder).bind(getItem(position))
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position).species) {
            "Human" -> HUMAN_CHARACTER
            "Alien" -> ALIEN_CHARACTER
            else -> {
                OTHER_CHARACTER
            }
        }

    }


}

class CharacterDiffCallBack : DiffUtil.ItemCallback<Person>() {
    override fun areItemsTheSame(oldItem: Person, newItem: Person): Boolean {
        return oldItem == newItem
    }

    override fun areContentsTheSame(oldItem: Person, newItem: Person): Boolean {
        return oldItem == newItem
    }
}

