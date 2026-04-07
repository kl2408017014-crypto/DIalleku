package com.example.dialleku

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DictionaryActivity : AppCompatActivity() {

    private lateinit var adapter: DictionaryAdapter
    private val allWords = mutableListOf<WordItem>()
    private var filteredWords = mutableListOf<WordItem>()

    data class WordItem(
        val malay: String, 
        val kelantan: String, 
        val kedah: String,
        val terengganu: String,
        val sabah: String,
        val sarawak: String,
        val english: String,
        val exKelantan: String,
        val exKedah: String,
        val exTerengganu: String,
        val exSabah: String,
        val exSarawak: String,
        var isExpanded: Boolean = false
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dictionary)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        setupData()
        
        val rv = findViewById<RecyclerView>(R.id.rvDictionary)
        adapter = DictionaryAdapter(filteredWords)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        val etSearch = findViewById<EditText>(R.id.etSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filter(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupData() {
        // --- KATEGORI: SAPAAN & ASAS ---
        allWords.add(WordItem("Saya", "Kawe", "Cek", "Ambe", "Sia", "Kamek", "I / Me", 
            "Kawey nok makey.", "Cek nak makan.", "Ambe nok makang.", "Sia mau makan.", "Kamek maok makan."))
        
        allWords.add(WordItem("Kamu", "Demo", "Hang", "Mung", "Kau", "Kitak", "You", 
            "Gapo demo buat tu?", "Hang buat apa tu?", "Mung buat mende tu?", "Kau buat apa tu?", "Kitak polah apa ya?"))

        allWords.add(WordItem("Apa Khabar", "Gapo khabor?", "Apa habaq?", "Mende kabo?", "Apa khabar?", "Apa khabar?", "How are you?", 
            "Demo gapo khabor?", "Hang apa habaq?", "Mung mende kabo?", "Kau apa khabar?", "Kitak apa khabar?"))

        allWords.add(WordItem("Terima Kasih", "Trimo kasih", "Terima kasih", "Trime kasih", "Terima kasih", "Terima kasih", "Thank You", 
            "Trimo kasih banyok.", "Terima kasih banyak.", "Trime kasih banyok.", "Terima kasih banyak.", "Terima kasih banyak."))

        // --- KATEGORI: ARAH & TRAVEL ---
        allWords.add(WordItem("Mana", "Mano", "Mana", "Mane", "Mana", "Sine", "Where", 
            "Mano stesen bas?", "Mana stesen bas?", "Mane stesen bas?", "Mana stesen bas?", "Sine stesen bas?"))

        allWords.add(WordItem("Pergi", "Gi", "Pi", "Gi", "Pi", "Pi", "Go", 
            "Kawey nok gi payoh.", "Cek nak pi pekan.", "Ambe nok gi pasor.", "Sia mau pi pekan.", "Kamek maok pi pasar."))

        allWords.add(WordItem("Jauh", "Jauh", "Jauh", "Jauh", "Jauh", "Jauh", "Far", 
            "Jauh lagi ko stesen?", "Jauh lagi ka stesen?", "Jauh lagi ke stesen?", "Jauh lagi kah stesen?", "Jauh lagi kah stesen?"))

        allWords.add(WordItem("Dekat", "Deke", "Dekat", "Deke", "Dekat", "Dekat", "Near", 
            "Dekat doh tu.", "Dekat dah tu.", "Deke dah tu.", "Dekat sudah itu.", "Dekat dah ya."))

        // --- KATEGORI: MAKANAN & MINUMAN ---
        allWords.add(WordItem("Makan", "Maka", "Makan", "Makang", "Makan", "Makan", "Eat", 
            "Jom kita gi makey.", "Jom kita pi makan.", "Jom kite gi makang.", "Mari kita pi makan.", "Jom kita pi makan."))

        allWords.add(WordItem("Air", "Ae", "Aia", "Air", "Air", "Aek", "Water", 
            "Bagi ae sejuk so.", "Bagi aiaq sejuk satu.", "Bagi air sejuk se.", "Bagi air sejuk satu.", "Minta aek sejuk sikok."))

        allWords.add(WordItem("Sedap", "Sedak", "Sedap", "Sedap", "Nyaman", "Nyaman", "Delicious",
            "Makey ni sedak ngoti!", "Makan ni sedap gila!", "Makang ni sedap sungguh!", "Makan ini nyaman betul!", "Makan tok nyaman na!"))

        allWords.add(WordItem("Pedas", "Pedah", "Pedas", "Pedah", "Pedas", "Pedas", "Spicy", 
            "Pedah nyo sambal ni!", "Pedas sungguh sambal ni.", "Pedah amat sambal ni!", "Pedas betul sambal ini.", "Pedas na sambal tok!"))

        // --- KATEGORI: SHOPPING ---
        allWords.add(WordItem("Berapa", "Brapo", "Bepa", "Brape", "Berapa", "Berapa", "How much",
            "Brapo hargo ni?", "Bepa harga ni?", "Brape harge ni?", "Berapa harga ini?", "Berapa rega tok?"))

        allWords.add(WordItem("Mahal", "Mahal", "Mahai", "Mahal", "Mahal", "Mahal", "Expensive", 
            "Mahal ngoti hargo ni!", "Mahai sangat harga ni!", "Mahal amat harge ni!", "Mahal betul harga ni!", "Mahal na rega tok!"))

        allWords.add(WordItem("Murah", "Muroh", "Murah", "Muroh", "Murah", "Murah", "Cheap",
            "Muroh sungguh ni.", "Murah gila ni.", "Muroh amat ni.", "Murah betul ini.", "Murah na tok."))

        // --- KATEGORI: NOMBOR ---
        allWords.add(WordItem("Satu", "So", "Satu", "Se", "Satu", "Satu", "One",
            "Bagi so.", "Bagi satu.", "Bagi se.", "Bagi satu.", "Bagi satu."))

        allWords.add(WordItem("Sepuluh", "Spuloh", "Sepuloh", "Spuloh", "Sepuluh", "Sepuluh", "Ten", 
            "Hargo ni spuloh ya.", "Harga ni sepuloh ja.", "Harge ni spuloh je.", "Harga ini sepuluh saja.", "Rega tok sepuluh jak."))

        // --- KATEGORI: KEADAAN ---
        allWords.add(WordItem("Cantik", "Comel", "Lawo", "Molek", "Lawa / Bisai", "Kacak", "Beautiful", 
            "Comel sungguh demo.", "Lawo gila hang.", "Molek benar mung.", "Lawa betul kau.", "Kacak na kitak."))

        allWords.add(WordItem("Sangat", "Sangat / ngoti", "Sangat", "Amat", "Betul", "Na", "Very",
            "Panas ngoti hari ni!", "Panas sangat hari ni.", "Panas amat hari ni.", "Panas betul hari ini.", "Panas na hari tok."))

        filteredWords.addAll(allWords)
    }

    private fun filter(text: String) {
        filteredWords.clear()
        if (text.isEmpty()) {
            filteredWords.addAll(allWords)
        } else {
            val query = text.lowercase()
            for (item in allWords) {
                if (item.malay.lowercase().contains(query) || 
                    item.kelantan.lowercase().contains(query) ||
                    item.kedah.lowercase().contains(query) ||
                    item.terengganu.lowercase().contains(query) ||
                    item.sabah.lowercase().contains(query) ||
                    item.sarawak.lowercase().contains(query) ||
                    item.english.lowercase().contains(query)) {
                    filteredWords.add(item)
                }
            }
        }
        adapter.notifyDataSetChanged()
    }

    class DictionaryAdapter(private val words: List<WordItem>) : 
        RecyclerView.Adapter<DictionaryAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvMalay: TextView = view.findViewById(R.id.tvMalay)
            val tvKelantan: TextView = view.findViewById(R.id.tvKelantan)
            val tvKedah: TextView = view.findViewById(R.id.tvKedah)
            val tvTerengganu: TextView = view.findViewById(R.id.tvTerengganu)
            val tvSabah: TextView = view.findViewById(R.id.tvSabah)
            val tvSarawak: TextView = view.findViewById(R.id.tvSarawak)
            val tvEnglish: TextView = view.findViewById(R.id.tvEnglish)
            val layoutExample: LinearLayout = view.findViewById(R.id.layoutExample)
            val tvExKelantan: TextView = view.findViewById(R.id.tvExKelantan)
            val tvExKedah: TextView = view.findViewById(R.id.tvExKedah)
            val tvExTerengganu: TextView = view.findViewById(R.id.tvExTerengganu)
            val tvExSabah: TextView = view.findViewById(R.id.tvExSabah)
            val tvExSarawak: TextView = view.findViewById(R.id.tvExSarawak)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_dictionary, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = words[position]
            holder.tvMalay.text = item.malay
            holder.tvKelantan.text = item.kelantan
            holder.tvKedah.text = item.kedah
            holder.tvTerengganu.text = item.terengganu
            holder.tvSabah.text = item.sabah
            holder.tvSarawak.text = item.sarawak
            holder.tvEnglish.text = "English: ${item.english}"
            
            holder.tvExKelantan.text = "Kelantan: ${item.exKelantan}"
            holder.tvExKedah.text = "Kedah: ${item.exKedah}"
            holder.tvExTerengganu.text = "Terengganu: ${item.exTerengganu}"
            holder.tvExSabah.text = "Sabah: ${item.exSabah}"
            holder.tvExSarawak.text = "Sarawak: ${item.exSarawak}"

            holder.layoutExample.visibility = if (item.isExpanded) View.VISIBLE else View.GONE

            holder.itemView.setOnClickListener {
                item.isExpanded = !item.isExpanded
                notifyItemChanged(position)
            }
        }

        override fun getItemCount() = words.size
    }
}
