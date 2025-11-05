package com.rayhan439.post5

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.rayhan439.post5.databinding.ActivityMainBinding
import com.rayhan439.post5.databinding.AddPostDialogBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val posts = mutableListOf<Post>()
    private lateinit var postAdapter: PostAdapter
    private var selectedImageUri: Uri? = null

    private lateinit var dialogBinding: AddPostDialogBinding
    private lateinit var postDialog: Dialog

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            dialogBinding.imagePreview.setImageURI(selectedImageUri)
            dialogBinding.imagePreview.isVisible = true
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            openGallery()
        } else {
            Toast.makeText(this, "Izin ditolak. Tidak dapat membuka galeri.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStoryRecyclerView()
        setupPostRecyclerView()
        setupDialog()

        binding.fabAddPost.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun setupDialog(){
        dialogBinding = AddPostDialogBinding.inflate(layoutInflater)
        postDialog = Dialog(this).apply {
            setContentView(dialogBinding.root)
            window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun setupStoryRecyclerView() {
        val stories = listOf(
            Story("teksa", R.drawable.gambar1),
            Story("minda", R.drawable.gambar2),
            Story("asep_ofc", R.drawable.gambar3),
            Story("inem", R.drawable.gambar1),
            Story("rina", R.drawable.gambar2),
            Story("rawr_ofc", R.drawable.gambar3),
            Story("sari", R.drawable.gambar1),
            Story("ratna", R.drawable.gambar2)
        )
        val storyAdapter = StoryAdapter(stories)
        binding.storiesRecyclerview.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = storyAdapter
        }
    }

    private fun setupPostRecyclerView() {
        postAdapter = PostAdapter(posts, {
            showEditPostDialog(it)
        }, {
            val position = posts.indexOf(it)
            posts.remove(it)
            postAdapter.notifyItemRemoved(position)
            Toast.makeText(this, "Post dihapus", Toast.LENGTH_SHORT).show()
        })
        binding.postsRecyclerview.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }
    }

    private fun showAddPostDialog() {
        dialogBinding.dialogTitle.text = "Tambah Post Baru"
        dialogBinding.usernameEdittext.text?.clear()
        dialogBinding.captionEdittext.text?.clear()
        dialogBinding.imagePreview.isVisible = false
        selectedImageUri = null

        dialogBinding.addImageButton.setOnClickListener { checkPermissionAndOpenGallery() }

        dialogBinding.saveButton.setOnClickListener {
            val username = dialogBinding.usernameEdittext.text.toString()
            val caption = dialogBinding.captionEdittext.text.toString()

            if (username.isNotEmpty() && caption.isNotEmpty() && selectedImageUri != null) {
                val newPost = Post(posts.size + 1, username, caption, selectedImageUri!!)
                posts.add(0, newPost) // Tambahkan di awal list
                postAdapter.notifyItemInserted(0)
                binding.postsRecyclerview.scrollToPosition(0)
                postDialog.dismiss()
            } else {
                Toast.makeText(this, "Isi semua kolom dan pilih gambar", Toast.LENGTH_SHORT).show()
            }
        }
        postDialog.show()
    }

    private fun showEditPostDialog(post: Post) {
        dialogBinding.dialogTitle.text = "Edit Post"
        dialogBinding.usernameEdittext.setText(post.username)
        dialogBinding.captionEdittext.setText(post.caption)
        dialogBinding.imagePreview.setImageURI(post.imageUri)
        dialogBinding.imagePreview.isVisible = true
        selectedImageUri = post.imageUri

        dialogBinding.addImageButton.setOnClickListener { checkPermissionAndOpenGallery() }

        dialogBinding.saveButton.setOnClickListener {
            val username = dialogBinding.usernameEdittext.text.toString()
            val caption = dialogBinding.captionEdittext.text.toString()

            if (username.isNotEmpty() && caption.isNotEmpty()) {
                val oldPosition = posts.indexOf(post)
                post.username = username
                post.caption = caption
                if (selectedImageUri != null) {
                    post.imageUri = selectedImageUri!!
                }
                postAdapter.notifyItemChanged(oldPosition)
                postDialog.dismiss()
                Toast.makeText(this, "Post diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Isi semua kolom", Toast.LENGTH_SHORT).show()
            }
        }
        postDialog.show()
    }

    private fun checkPermissionAndOpenGallery() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                openGallery()
            }
            shouldShowRequestPermissionRationale(permission) -> {
                Toast.makeText(this, "Izin galeri dibutuhkan untuk memilih gambar.", Toast.LENGTH_LONG).show()
                requestPermissionLauncher.launch(permission)
            }
            else -> {
                requestPermissionLauncher.launch(permission)
            }
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }
}