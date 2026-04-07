package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class VideoSessionActivity : AppCompatActivity() {

    data class VideoContent(
        val videoResId: Int,
        val dialectWord: String,
        val malayMeaning: String,
        val englishMeaning: String
    )

    private lateinit var videoView: VideoView
    private lateinit var tvSubtitle: TextView
    private lateinit var tvMeaning: TextView
    private lateinit var tvEnglishMeaning: TextView
    private lateinit var btnContinue: MaterialButton
    private lateinit var tvDialectLabel: TextView
    private lateinit var progressBar: ProgressBar

    private var currentDialectId: String = "kelantan"
    private var currentIndex = 0
    private var score = 0
    private val videoList = mutableListOf<VideoContent>()
    private val reviewList = ArrayList<ReviewItem>()

    private val quizResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val isCorrect = result.data?.getBooleanExtra("isCorrect", false) ?: false
            val userAnswer = result.data?.getStringExtra("userAnswer") ?: ""
            val correctAnswer = result.data?.getStringExtra("correctAnswer") ?: ""
            val word = result.data?.getStringExtra("word") ?: ""

            if (isCorrect) score++

            reviewList.add(ReviewItem(
                question = "What is '$word'?",
                userAnswer = userAnswer,
                correctAnswer = correctAnswer,
                isCorrect = isCorrect
            ))

            goToNextVideoOrFinish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_session)

        // Hanya ambil dialectId, buang pergantungan pada scenarioId
        currentDialectId = intent.getStringExtra("dialectId") ?: "kelantan"

        initViews()
        loadVideoData()
        setupListeners()
        displayCurrentVideo()
    }

    private fun initViews() {
        videoView = findViewById(R.id.videoView)
        tvSubtitle = findViewById(R.id.tvSubtitle)
        tvMeaning = findViewById(R.id.tvMeaning)
        tvEnglishMeaning = findViewById(R.id.tvEnglishMeaning)
        btnContinue = findViewById(R.id.btnContinue)
        tvDialectLabel = findViewById(R.id.tvDialectLabel)
        progressBar = findViewById(R.id.videoProgress)
    }

    private fun loadVideoData() {
        videoList.clear()
        when (currentDialectId) {
            "kelantan" -> {
                videoList.add(VideoContent(R.raw.kawey, "Kawe", "Saya", "I / Me"))
                videoList.add(VideoContent(R.raw.gi, "Gi", "Pergi", "Go"))
                videoList.add(VideoContent(R.raw.bereh, "Bereh", "Beres / OK", "Settled / OK"))
                videoList.add(VideoContent(R.raw.bukey, "Bukey", "Bukan", "Not"))
                videoList.add(VideoContent(R.raw.pehey, "Pehey", "Faham", "Understand"))
            }
            "kedah" -> {
                videoList.add(VideoContent(R.raw.habaq, "Habaq", "Beritahu", "Tell"))
                videoList.add(VideoContent(R.raw.ligan, "Ligan", "Kejar", "Chase"))
                videoList.add(VideoContent(R.raw.qenyeh, "Qenyeh", "Sengih", "Grin"))
                videoList.add(VideoContent(R.raw.menyoghok, "Menyoghok", "Sarapan", "Breakfast"))
                videoList.add(VideoContent(R.raw.gheyau, "Gheyau", "Menangis", "Cry"))
            }
            "terengganu" -> {
                videoList.add(VideoContent(R.raw.bakpe, "Bakpe", "Kenapa", "Why"))
                videoList.add(VideoContent(R.raw.dang, "Dang", "Sempat", "Have time"))
                videoList.add(VideoContent(R.raw.dokdang, "Dok dang", "Tak sempat", "No time"))
                videoList.add(VideoContent(R.raw.belake, "Belake", "Semua", "All"))
                videoList.add(VideoContent(R.raw.lening, "Lening", "Sekarang", "Now"))
            }
            "sabah" -> {
                videoList.add(VideoContent(R.raw.sa, "Sia", "Saya", "I / Me"))
                videoList.add(VideoContent(R.raw.bubut, "Bubut", "Kejar", "Chase"))
                videoList.add(VideoContent(R.raw.jepit, "Jepit", "Selipar", "Sandals"))
                videoList.add(VideoContent(R.raw.sumandak, "Sumandak", "Gadis", "Girl"))
                videoList.add(VideoContent(R.raw.akun, "Akun", "Setuju", "Agree"))
            }
            "sarawak" -> {
                videoList.add(VideoContent(R.raw.kamek, "Kamek", "Saya", "I / Me"))
                videoList.add(VideoContent(R.raw.kenak, "Kenak", "Kenapa", "Why"))
                videoList.add(VideoContent(R.raw.kelak, "Kelak", "Nanti", "Later"))
                videoList.add(VideoContent(R.raw.engkah, "Engkah", "Letak", "Put"))
                videoList.add(VideoContent(R.raw.congek, "Congek", "Sombong", "Arrogant"))
            }
        }
    }

    private fun displayCurrentVideo() {
        if (videoList.isEmpty()) return
        val currentVideo = videoList[currentIndex]
        
        tvSubtitle.text = currentVideo.dialectWord
        tvMeaning.text = currentVideo.malayMeaning
        tvEnglishMeaning.text = currentVideo.englishMeaning
        
        val dialectName = currentDialectId.replaceFirstChar { it.uppercase() }
        tvDialectLabel.text = dialectName

        progressBar.max = videoList.size
        progressBar.progress = currentIndex + 1

        val videoPath = "android.resource://$packageName/${currentVideo.videoResId}"
        videoView.setVideoPath(videoPath)
        videoView.requestFocus()
        videoView.start()
        
        btnContinue.text = "TEST MY KNOWLEDGE"
    }

    private fun setupListeners() {
        findViewById<MaterialCardView>(R.id.btnClose).setOnClickListener { finish() }

        findViewById<LinearLayout>(R.id.btnHearAgain).setOnClickListener {
            videoView.seekTo(0)
            videoView.start()
        }

        videoView.setOnClickListener {
            if (videoView.isPlaying) {
                videoView.pause()
            } else {
                videoView.start()
            }
        }

        btnContinue.setOnClickListener {
            val currentVideo = videoList[currentIndex]
            val intent = Intent(this, VideoQuizActivity::class.java)
            intent.putExtra("dialectId", currentDialectId)
            intent.putExtra("word", currentVideo.dialectWord)
            intent.putExtra("answer", currentVideo.malayMeaning)
            intent.putExtra("index", currentIndex)
            intent.putExtra("videoResId", currentVideo.videoResId)
            quizResultLauncher.launch(intent)
        }
    }

    private fun goToNextVideoOrFinish() {
        if (currentIndex < videoList.size - 1) {
            currentIndex++
            displayCurrentVideo()
        } else {
            val intent = if (score == videoList.size) {
                Intent(this, PerfectScoreActivity::class.java)
            } else {
                Intent(this, ResultActivity::class.java)
            }
            
            intent.putExtra("score", score)
            intent.putExtra("total", videoList.size)
            intent.putExtra("dialectId", currentDialectId)
            intent.putExtra("scenarioId", "video_mastery") // Set default scenario name
            intent.putExtra("gameType", "video")
            intent.putParcelableArrayListExtra("reviewList", reviewList)
            
            startActivity(intent)
            finish()
        }
    }
}
