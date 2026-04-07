package com.example.dialleku

data class StateCulture(
    val stateName: String,
    val description: String,
    val food: String,
    val landmark: String,
    val funFact: String
)

object CultureProvider {
    val data = mapOf(
        "kelantan" to StateCulture(
            "Kelantan",
            "Known as the 'Cradle of Malay Culture', Kelantan is a vibrant state where ancient traditions like Wau Bulan, Wayang Kulit, and Dikir Barat are still very much alive today.",
            "Nasi Kerabu (Blue Rice) & Ayam Percik",
            "Pasar Besar Siti Khadijah",
            "The name 'Kelantan' is said to be derived from 'Kilatan' or 'Lightning', referring to the bright flashes seen by ancient sailors!"
        ),
        "kedah" to StateCulture(
            "Kedah",
            "Proudly called the 'Rice Bowl of Malaysia', Kedah features vast, beautiful paddy fields and is home to one of the oldest continuous sultanates in the world.",
            "Laksa Kedah & Gulai Batang Pisang",
            "Mount Jerai (Gunung Jerai)",
            "Kedah is the site of the ancient Bujang Valley, an archaeological wonder dating back over 2,000 years!"
        ),
        "terengganu" to StateCulture(
            "Terengganu",
            "A coastal gem famous for its breathtaking islands, traditional boat-making craftsmanship, and the graceful 'Ulek Mayang' dance.",
            "Nasi Dagang & Keropok Lekor",
            "Crystal Mosque (Masjid Kristal)",
            "Terengganu has the longest coastline in Peninsular Malaysia, stretching over 244 kilometers of sandy beaches!"
        ),
        "sabah" to StateCulture(
            "Sabah",
            "Known as the 'Land Below the Wind', Sabah is a paradise of biodiversity, home to over 30 distinct ethnic groups and the majestic Mount Kinabalu.",
            "Hinava (Raw Fish Salad) & Tuaran Mee",
            "Mount Kinabalu (Tallest in SE Asia)",
            "Sabah is one of the few places on Earth where you can still find the endangered Orangutans in the wild!"
        ),
        "sarawak" to StateCulture(
            "Sarawak",
            "The 'Land of the Hornbills' is Malaysia's largest state, covered in ancient rainforests and rich with the heritage of its diverse indigenous tribes.",
            "Sarawak Laksa & Kek Lapis (Layer Cake)",
            "Mulu Caves (UNESCO World Heritage Site)",
            "The Sarawak Chamber in Mulu Caves is the largest cave chamber in the world by area—it could fit 40 Boeing 747 aircraft!"
        )
    )
}
