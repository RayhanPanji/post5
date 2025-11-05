package com.rayhan439.post5

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.rayhan439.post5.databinding.PostItemBinding

class PostAdapter(
    private val posts: MutableList<Post>,
    private val onEdit: (Post) -> Unit,
    private val onDelete: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            PostViewHolder {
        val binding = PostItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    override fun getItemCount() = posts.size

    inner class PostViewHolder(private val binding: PostItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post) {
            binding.username.text = post.username
            binding.caption.text = post.caption
            binding.postImage.setImageURI(post.imageUri)
            binding.userAvatar.setImageResource(R.drawable.ic_launcher_background) // Placeholder

            binding.moreOptions.setOnClickListener {
                val popup = PopupMenu(binding.root.context, it)
                popup.menuInflater.inflate(R.menu.post_menu, popup.menu)
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.menu_edit -> {
                            onEdit(post)
                            true
                        }
                        R.id.menu_delete -> {
                            onDelete(post)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }
    }
}