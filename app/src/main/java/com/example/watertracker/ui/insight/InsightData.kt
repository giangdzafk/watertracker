package com.example.watertracker.ui.insight

import android.content.Context

object InsightData {

    /**
     * Returns the insight list in the language matching the current app locale.
     * Falls back to English for any language other than Vietnamese.
     */
    fun getItems(context: Context): List<InsightItem> {
        val lang = context.resources.configuration.locales[0].language
        return if (lang == "vi") viItems else enItems
    }

    // ── English ───────────────────────────────────────────────────────────

    private val enItems: List<InsightItem> = listOf(

        InsightItem(
            title       = "Avoid These Water Drinking Mistakes",
            description = "Even when drinking water you can make mistakes that affect your health.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Did you know that even when you drink water, you can make some mistakes to affect your health? " +
                          "Let's explore the most common water-drinking mistakes and how you can avoid them.",
            sections    = listOf(
                InsightSection(1, "Not Drinking Enough Water",
                    "Dehydration can lead to a range of health problems, including headaches, fatigue, and constipation. " +
                    "Your specific water needs may vary depending on many factors. Therefore, you can use our app to get your personal daily intake target and reminders to help you stay hydrated."),
                InsightSection(2, "Drink Too Much Water",
                    "Over-hydration can lead to hyponatremia, a condition where your body has too much water and not enough sodium. This is dangerous for athletes and people with heart or kidney problems. " +
                    "Symptoms of hyponatremia include nausea, headache, confusion, seizures, and even coma in severe cases."),
                InsightSection(3, "Not Drinking Clean Water",
                    "Make sure that the water you're drinking is clean and free from harmful contaminants. If you're unsure about the quality of your tap water, consider using a water filter or purchasing bottled water."),
                InsightSection(4, "Drink Too Quickly",
                    "When you drink water too quickly, it can lead to bloating, discomfort, and even nausea. Also, your body doesn't have enough time to absorb the water properly so you may find yourself having to use the restroom frequently."),
                InsightSection(5, "Drink Cold Water",
                    "Cold water can cause blood vessels to constrict, which can slow down digestion and reduce blood flow to organs. Additionally, drinking very cold water may cause headaches or migraines in some people."),
                InsightSection(6, "Skip Water Before Bed",
                    "Your body is still performing important functions such as repairing tissues and removing toxins. " +
                    "Besides, not drinking enough water before bed can lead to dehydration, which can cause headaches, dry mouth, and even impact your quality of sleep."),
                InsightSection(7, "",
                    "In conclusion, drinking water is an important part of a healthy lifestyle, but it is important to avoid common water drinking mistakes. " +
                    "By paying attention to the right amount, timing, and quality of your water, you can ensure that you are staying hydrated and protecting your health.")
            )
        ),

        InsightItem(
            title       = "Drink Water on an Empty Stomach?",
            description = "Proper hydration boosts energy, improves skin health, and keeps organs functioning.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Water is the foundation of every function in your body. From your brain " +
                    "to your bloodstream, staying hydrated delivers benefits that no supplement " +
                    "can replicate.",
            sections    = listOf(
                InsightSection(1, "Boosts Energy Levels",
                    "Even mild dehydration can reduce physical and mental energy by up to 20%. " +
                    "Staying hydrated keeps your blood flowing well, delivering oxygen and nutrients to muscles and the brain."),
                InsightSection(2, "Improves Skin Health",
                    "Water flushes out toxins and maintains skin elasticity. Consistently hydrated " +
                    "skin looks plumper, clearer, and has a more youthful glow with fewer visible fine lines."),
                InsightSection(3, "Supports Organ Function",
                    "Your kidneys, liver, and digestive system all depend on adequate water to " +
                    "filter waste, produce bile, and process food. Hydration is essential for every organ to perform its role.")
            )
        ),

        InsightItem(
            title       = "Benefits of Staying Hydrated",
            description = "Proper hydration boosts energy, improves skin health, and keeps organs functioning.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Water is the foundation of every function in your body. From your brain " +
                          "to your bloodstream, staying hydrated delivers benefits that no supplement " +
                          "can replicate.",
            sections    = listOf(
                InsightSection(1, "Boosts Energy Levels",
                    "Even mild dehydration can reduce physical and mental energy by up to 20%. " +
                    "Staying hydrated keeps your blood flowing well, delivering oxygen and nutrients to muscles and the brain."),
                InsightSection(2, "Improves Skin Health",
                    "Water flushes out toxins and maintains skin elasticity. Consistently hydrated " +
                    "skin looks plumper, clearer, and has a more youthful glow with fewer visible fine lines."),
                InsightSection(3, "Supports Organ Function",
                    "Your kidneys, liver, and digestive system all depend on adequate water to " +
                    "filter waste, produce bile, and process food. Hydration is essential for every organ to perform its role.")
            )
        ),

        InsightItem(
            title       = "Best Times to Drink Water",
            description = "Drinking water at the right times maximises its effectiveness on your body.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Not all sips are equal. Timing your water intake around key moments in " +
                          "the day amplifies its benefits — from metabolism to digestion to athletic performance.",
            sections    = listOf(
                InsightSection(1, "First Thing in the Morning",
                    "Drink a glass of water immediately after waking to rehydrate after 6–8 hours " +
                    "without intake. This kick-starts your metabolism and helps flush out overnight toxins from the body."),
                InsightSection(2, "Before Every Meal",
                    "Drinking water 20–30 minutes before eating improves digestion and naturally " +
                    "reduces hunger, helping with portion control and calorie management throughout the day."),
                InsightSection(3, "Before and After Exercise",
                    "Drink 300–500 ml before a workout and replenish fluid losses right after. " +
                    "During intense exercise, sip 150–200 ml every 15 minutes to maintain performance and prevent cramping.")
            )
        ),

        InsightItem(
            title       = "Benefits of Drinking Lemon Water",
            description = "Drinking water at the right times maximises its effectiveness on your body.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Lemon water is a popular and refreshing drink. It also affects your body when you drink it. " +
                          "Let's explore the top benefits of drinking lemon water.",
            sections    = listOf(
                InsightSection(1, "Improve Digestive Health",
                    "Lemons contain compounds that stimulate the production of digestive juices, which can help " +
                    "ease indigestion and bloating. The citric acid in lemons also helps to break down food in your stomach and improve nutrient absorption."),
                InsightSection(2, "Maintain Mineral Balance",
                    "Lemon water is rich in minerals, which are essential for maintaining healthy bodily functions such as " +
                    "nerve and muscle function, blood pressure regulation, and bone health."),
                InsightSection(3, "Improve Eyesight",
                    "Lemons contain high levels of vitamin C and antioxidants, which can help protect your eyes from damage caused by free radicals. " +
                    "Regularly drinking lemon water may also help reduce the risk of age-related macular degeneration, which can lead to vision loss."),
                InsightSection(4, "Make Skin Soft",
                    "The vitamin C in lemons helps to boost collagen production, which can make your skin look smoother and firmer. " +
                    "Drinking lemon water can also help to hydrate your skin and improve its overall appearance."),
                InsightSection(5, "Support Liver Health",
                    "The compounds found in lemons can help to detoxify your liver and improve its overall function. " +
                    "Drinking lemon water regularly can help to reduce the risk of liver disease and other liver-related problems."),
                InsightSection(6, "Boost Metabolism",
                    "The citric acid in lemons has been shown to stimulate the production of enzymes that are involved in the breakdown of fats. " +
                    "This can help your body burn calories more efficiently, making it easier to maintain a healthy weight."),
                InsightSection(7, "Reduce Inflammation",
                    "Lemons have anti-inflammatory properties that can help reduce inflammation in the body. " +
                    "Inflammation is linked to a range of health problems, including arthritis, heart disease, and cancer. Drinking lemon water regularly can help to reduce inflammation and improve your overall health."),
                InsightSection(8, "Maintain pH Balance",
                    "Despite their acidic taste, lemons have an alkalizing effect on the body. " +
                    "Drinking lemon water can help to neutralize excess acid in the body and maintain a healthy pH balance."),
                InsightSection(9, "Reduce Coffee Cravings",
                    "Lemon water can provide a natural energy boost without the need for caffeine. " +
                    "Drinking lemon water in the morning can help to stimulate your body and mind, providing a natural pick-me-up to start your day."),
                InsightSection(10, " ",
                    "By drinking lemon water, you can enjoy a refreshing and healthy beverage that will keep you hydrated. " +
                    "Adding lemon water to your daily routine is a simple yet effective way to enhance your overall health and well-being.")
            )
        ),

        InsightItem(
            title       = "Hydration & Skin Glow",
            description = "Replacing beverages with water can noticeably improve skin clarity.",
            category    = InsightCategory.BEAUTY,
            coverBody   = "Your skin is the largest organ in the body — and one of the first to " +
                          "show the effects of dehydration. Discover how water transforms your complexion from the inside out.",
            sections    = listOf(
                InsightSection(1, "Water as a Natural Cleanser",
                    "Drinking adequate water helps flush out toxins that would otherwise be " +
                    "expelled through the skin as pimples or dullness. A well-hydrated body produces cleaner, clearer skin from within."),
                InsightSection(2, "Maintaining Skin Elasticity",
                    "Water keeps skin cells plump and flexible. Dehydrated skin loses elasticity, " +
                    "making fine lines and wrinkles more visible. Consistent hydration is one of the most effective anti-aging strategies available."),
                InsightSection(3, "Replacing Sugary Drinks",
                    "Substituting sodas and juices with water reduces sugar intake, which directly " +
                    "decreases inflammation and breakouts. Many people see clearer skin within just 2–4 weeks of switching.")
            )
        ),

        InsightItem(
            title       = "Water for Healthy Hair",
            description = "Staying hydrated strengthens hair from within, reducing breakage and promoting growth.",
            category    = InsightCategory.BEAUTY,
            coverBody   = "Beautiful hair starts from the inside. The moisture your hair needs to " +
                          "stay strong, shiny, and full doesn't just come from conditioner — it comes from how much you drink.",
            sections    = listOf(
                InsightSection(1, "Hydration Reaches the Scalp",
                    "The scalp needs moisture to produce healthy oils that coat and protect each hair strand. " +
                    "Dehydration leads to a dry, flaky scalp and weakened hair follicles that shed more easily."),
                InsightSection(2, "Reducing Breakage",
                    "Hair strands are approximately 25% water. When internal hydration is low, " +
                    "hair becomes brittle and prone to breakage. Drinking enough water maintains the moisture balance inside each strand."),
                InsightSection(3, "Promoting Growth",
                    "Hair follicles require a steady nutrient supply carried by blood. Proper " +
                    "hydration ensures efficient blood circulation to the scalp, delivering the vitamins and minerals needed for healthy, faster growth.")
            )
        ),

        InsightItem(
            title       = "Morning Hydration Ritual",
            description = "Starting your day with a glass of water kick-starts metabolism and mental focus.",
            category    = InsightCategory.SELF_CARE,
            coverBody   = "How you begin your morning sets the tone for your entire day. A simple " +
                          "hydration ritual before anything else can sharpen your mind, energise your body, and build a lasting healthy habit.",
            sections    = listOf(
                InsightSection(1, "Why Morning Water Matters",
                    "After sleep, your body has gone without water for hours. Blood becomes slightly thicker, " +
                    "metabolism slows, and the brain is less alert. A glass of water immediately reverses all three effects."),
                InsightSection(2, "Kick-Starting Metabolism",
                    "Cold or room-temperature water in the morning activates your digestive system " +
                    "and can boost metabolic rate by 24–30% for up to 60 minutes, supporting healthy weight management over time."),
                InsightSection(3, "Building the Habit",
                    "Place a glass of water on your bedside table the night before. Drink it " +
                    "before checking your phone. This simple cue-routine-reward loop makes morning hydration effortless within two weeks.")
            )
        ),

        InsightItem(
            title       = "Mindful Drinking Habits",
            description = "Sipping water consistently rather than gulping supports better absorption.",
            category    = InsightCategory.SELF_CARE,
            coverBody   = "Being intentional about how and when you hydrate transforms a mundane " +
                          "task into a form of self-care. Small shifts in awareness lead to dramatically better hydration outcomes.",
            sections    = listOf(
                InsightSection(1, "Sip, Don't Gulp",
                    "Slow, conscious sipping allows the small intestine to absorb water gradually " +
                    "rather than passing it directly to the bladder. Aim for small sips spread across 10–15 minutes per glass."),
                InsightSection(2, "Listen to Your Body",
                    "Notice the colour of your urine — pale yellow means well-hydrated; dark yellow signals a deficit. " +
                    "Use this simple feedback loop to adjust your intake throughout the day without strict counting."),
                InsightSection(3, "Making Water Enjoyable",
                    "Add slices of lemon, cucumber, or mint to plain water to improve taste " +
                    "without adding significant calories or sugar. When water tastes better, you naturally drink more of it each day.")
            )
        ),

        InsightItem(
            title       = "Hydration Plan for Fitness",
            description = "Drink 500 ml two hours before exercise and keep sipping during your workout.",
            category    = InsightCategory.HEALTH,
            coverBody   = "Whether you're training for a marathon or taking a daily walk, hydration " +
                          "is the single most impactful performance variable under your control. Here's how to use it strategically.",
            sections    = listOf(
                InsightSection(1, "Pre-Workout Hydration",
                    "Drink 400–600 ml of water 2 hours before exercise and another 200 ml 15 minutes before starting. " +
                    "This pre-loads your muscles and reduces the risk of early fatigue and cramping."),
                InsightSection(2, "During Exercise",
                    "Aim for 150–250 ml every 15–20 minutes during moderate activity. For sessions " +
                    "longer than 60 minutes or in hot conditions, consider an electrolyte drink to replace sodium and potassium lost in sweat."),
                InsightSection(3, "Post-Workout Recovery",
                    "Weigh yourself before and after exercise. For every kilogram lost, drink " +
                    "1.5 litres over the next few hours. Rehydration accelerates muscle recovery and reduces next-day soreness significantly.")
            )
        ),

        InsightItem(
            title       = "Drink Water on an Empty Stomach",
            description = "Drinking water before meals aids digestion and helps control portion sizes.",
            category    = InsightCategory.HEALTH,
            coverBody   = "The Japanese wellness practice of drinking water first thing in the morning on an empty stomach " +
                          "has been linked to improved digestion, weight management, and overall vitality.",
            sections    = listOf(
                InsightSection(1, "Activating Digestion",
                    "Water on an empty stomach stimulates the gastric lining to produce digestive enzymes, " +
                    "preparing the body to process the upcoming meal more efficiently with less bloating."),
                InsightSection(2, "Controlling Portion Sizes",
                    "Drinking 250–350 ml 30 minutes before a meal can reduce calorie intake at that meal by 13–15%, " +
                    "according to research. Water creates a sense of fullness that takes the edge off hunger."),
                InsightSection(3, "Improving Nutrient Absorption",
                    "A hydrated gut lining allows vitamins and minerals from food to pass into the bloodstream more effectively. " +
                    "Starting meals after drinking water is a simple way to get more from the food you eat.")
            )
        ),

        InsightItem(
            title       = "Protect Your Heart",
            description = "Staying well-hydrated helps your heart pump blood more efficiently.",
            category    = InsightCategory.CARDIOVASCULAR,
            coverBody   = "Your heart beats over 100,000 times a day to keep you alive. Give it " +
                          "the support it deserves — starting with one of the most powerful and overlooked tools: adequate hydration.",
            sections    = listOf(
                InsightSection(1, "How Hydration Supports the Heart",
                    "Blood is roughly 90% water. When hydration drops, blood thickens, forcing the heart to work harder " +
                    "to pump it through arteries and veins. Staying hydrated keeps blood viscosity in the optimal range."),
                InsightSection(2, "Reducing Cardiac Strain",
                    "Studies show that people who drink five or more glasses of water per day have a significantly lower risk " +
                    "of fatal coronary heart disease compared to those who drink two or fewer. Even modest increases matter."),
                InsightSection(3, "Daily Habits That Help",
                    "Distribute your water intake evenly throughout the day rather than drinking large amounts at once. " +
                    "This steady approach keeps blood volume stable and reduces peaks of cardiac strain on the heart muscle.")
            )
        ),

        InsightItem(
            title       = "Blood Pressure & Hydration",
            description = "Dehydration can raise blood pressure. Consistent water intake keeps it healthy.",
            category    = InsightCategory.CARDIOVASCULAR,
            coverBody   = "Blood pressure responds directly to hydration status. Understanding this connection gives you " +
                          "a powerful, drug-free tool for maintaining cardiovascular health every single day.",
            sections    = listOf(
                InsightSection(1, "Dehydration Raises Blood Pressure",
                    "When fluid levels drop, the body releases vasopressin, a hormone that constricts blood vessels to conserve water. " +
                    "Narrower vessels mean higher pressure. Consistent water intake prevents this response."),
                InsightSection(2, "The Sodium Connection",
                    "Excess sodium draws water out of cells and the bloodstream, concentrating the blood and raising pressure. " +
                    "Drinking adequate water helps flush excess sodium through the kidneys, naturally supporting healthier readings."),
                InsightSection(3, "Monitoring Your Intake",
                    "If you have high blood pressure, tracking your daily water intake is as important as monitoring sodium. " +
                    "Aim for 30 ml per kilogram of body weight per day as a baseline, and consult your doctor for personalised guidance.")
            )
        ),

        InsightItem(
            title       = "Cardiovascular Benefits",
            description = "Regular hydration reduces the risk of blood clots and supports healthy circulation.",
            category    = InsightCategory.CARDIOVASCULAR,
            coverBody   = "The long-term rewards of staying consistently well-hydrated go far beyond quenching thirst. " +
                          "Your entire cardiovascular system — from capillaries to the heart itself — functions better when you drink enough.",
            sections    = listOf(
                InsightSection(1, "Preventing Blood Clots",
                    "Adequate hydration keeps blood cells from sticking together, significantly reducing the risk of dangerous clots. " +
                    "Dehydrated blood is more likely to clot, which can lead to stroke or deep vein thrombosis."),
                InsightSection(2, "Supporting Healthy Circulation",
                    "Water helps maintain the volume and fluidity of blood, enabling it to carry oxygen and nutrients to every tissue efficiently. " +
                    "Good circulation means more energy, faster healing, and better organ function."),
                InsightSection(3, "Long-Term Heart Health",
                    "Decades of research confirm that people who maintain consistent hydration habits across their lifetime " +
                    "have lower rates of hypertension, heart failure, and stroke. Water is the simplest cardiovascular medicine available.")
            )
        )
    )

    // ── Tiếng Việt ────────────────────────────────────────────────────────

    private val viItems: List<InsightItem> = listOf(

        InsightItem(
            title       = "Tránh Những Sai Lầm Khi Uống Nước",
            description = "Ngay cả khi uống nước, bạn vẫn có thể mắc những sai lầm ảnh hưởng đến sức khỏe.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Bạn có biết rằng ngay cả khi uống nước, bạn vẫn có thể mắc một số sai lầm ảnh hưởng đến sức khỏe không? " +
                          "Hãy cùng khám phá những sai lầm phổ biến nhất khi uống nước và cách tránh chúng.",
            sections    = listOf(
                InsightSection(1, "Không Uống Đủ Nước",
                    "Mất nước có thể dẫn đến nhiều vấn đề sức khỏe, bao gồm đau đầu, mệt mỏi và táo bón. " +
                    "Nhu cầu nước của bạn có thể khác nhau tùy theo nhiều yếu tố. Do đó, bạn có thể sử dụng ứng dụng của chúng tôi để có mục tiêu lượng nước hàng ngày và lời nhắc nhở giúp bạn duy trì đủ nước."),
                InsightSection(2, "Uống Quá Nhiều Nước",
                    "Uống quá nhiều nước có thể dẫn đến hạ natri máu, tình trạng cơ thể có quá nhiều nước và không đủ natri. " +
                    "Điều này nguy hiểm cho vận động viên và người có vấn đề về tim hoặc thận. Các triệu chứng bao gồm buồn nôn, đau đầu, lú lẫn, co giật, thậm chí hôn mê trong trường hợp nghiêm trọng."),
                InsightSection(3, "Không Uống Nước Sạch",
                    "Đảm bảo rằng nước bạn uống sạch và không có chất gây hại. " +
                    "Nếu bạn không chắc về chất lượng nước máy, hãy cân nhắc sử dụng bộ lọc nước hoặc mua nước đóng chai."),
                InsightSection(4, "Uống Quá Nhanh",
                    "Khi uống nước quá nhanh, có thể dẫn đến đầy bụng, khó chịu và thậm chí buồn nôn. " +
                    "Ngoài ra, cơ thể không có đủ thời gian để hấp thụ nước đúng cách nên bạn có thể thấy mình phải đi vệ sinh thường xuyên."),
                InsightSection(5, "Uống Nước Lạnh",
                    "Nước lạnh có thể khiến các mạch máu co lại, làm chậm quá trình tiêu hóa và giảm lưu lượng máu đến các cơ quan. " +
                    "Ngoài ra, uống nước rất lạnh có thể gây đau đầu hoặc đau nửa đầu ở một số người."),
                InsightSection(6, "Bỏ Qua Nước Trước Khi Ngủ",
                    "Cơ thể bạn vẫn đang thực hiện các chức năng quan trọng như sửa chữa mô và loại bỏ độc tố. " +
                    "Hơn nữa, không uống đủ nước trước khi ngủ có thể dẫn đến mất nước, gây đau đầu, khô miệng và thậm chí ảnh hưởng đến chất lượng giấc ngủ."),
                InsightSection(7, "",
                    "Tóm lại, uống nước là một phần quan trọng của lối sống lành mạnh, nhưng điều quan trọng là tránh những sai lầm phổ biến khi uống nước. " +
                    "Bằng cách chú ý đến lượng nước đúng, thời điểm và chất lượng nước, bạn có thể đảm bảo rằng mình đang giữ đủ nước và bảo vệ sức khỏe.")
            )
        ),

        InsightItem(
            title       = "Uống Nước Lúc Bụng Đói?",
            description = "Hydrat hóa đúng cách tăng cường năng lượng, cải thiện sức khỏe làn da và giữ cho các cơ quan hoạt động tốt.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Nước là nền tảng của mọi chức năng trong cơ thể bạn. Từ não đến mạch máu, " +
                    "giữ đủ nước mang lại những lợi ích mà không có thực phẩm bổ sung nào có thể thay thế.",
            sections    = listOf(
                InsightSection(1, "Tăng Cường Mức Năng Lượng",
                    "Ngay cả mất nước nhẹ cũng có thể làm giảm năng lượng thể chất và tinh thần đến 20%. " +
                    "Giữ đủ nước giúp máu lưu thông tốt, cung cấp oxy và chất dinh dưỡng cho cơ bắp và não."),
                InsightSection(2, "Cải Thiện Sức Khỏe Làn Da",
                    "Nước giúp đào thải độc tố và duy trì độ đàn hồi của da. " +
                    "Da được hydrat hóa đầy đủ trông căng bóng hơn, sáng hơn và có vẻ tươi trẻ hơn với ít nếp nhăn hơn."),
                InsightSection(3, "Hỗ Trợ Chức Năng Các Cơ Quan",
                    "Thận, gan và hệ tiêu hóa của bạn đều phụ thuộc vào lượng nước đầy đủ để lọc chất thải, sản xuất mật và xử lý thức ăn. " +
                    "Hydrat hóa là cần thiết cho mọi cơ quan hoạt động đúng vai trò.")
            )
        ),

        InsightItem(
            title       = "Lợi Ích Của Việc Giữ Đủ Nước",
            description = "Hydrat hóa đúng cách tăng cường năng lượng, cải thiện sức khỏe làn da và giữ cho các cơ quan hoạt động tốt.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Nước là nền tảng của mọi chức năng trong cơ thể bạn. Từ não đến mạch máu, " +
                          "giữ đủ nước mang lại những lợi ích mà không có thực phẩm bổ sung nào có thể thay thế.",
            sections    = listOf(
                InsightSection(1, "Tăng Cường Mức Năng Lượng",
                    "Ngay cả mất nước nhẹ cũng có thể làm giảm năng lượng thể chất và tinh thần đến 20%. " +
                    "Giữ đủ nước giúp máu lưu thông tốt, cung cấp oxy và chất dinh dưỡng cho cơ bắp và não."),
                InsightSection(2, "Cải Thiện Sức Khỏe Làn Da",
                    "Nước giúp đào thải độc tố và duy trì độ đàn hồi của da. " +
                    "Da được hydrat hóa đầy đủ trông căng bóng hơn, sáng hơn và có vẻ tươi trẻ hơn với ít nếp nhăn hơn."),
                InsightSection(3, "Hỗ Trợ Chức Năng Các Cơ Quan",
                    "Thận, gan và hệ tiêu hóa của bạn đều phụ thuộc vào lượng nước đầy đủ để lọc chất thải, sản xuất mật và xử lý thức ăn. " +
                    "Hydrat hóa là cần thiết cho mọi cơ quan hoạt động đúng vai trò.")
            )
        ),

        InsightItem(
            title       = "Thời Điểm Tốt Nhất Để Uống Nước",
            description = "Uống nước đúng thời điểm giúp tối đa hóa hiệu quả của nước đối với cơ thể bạn.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Không phải mọi ngụm nước đều như nhau. Uống nước vào những thời điểm quan trọng trong ngày " +
                          "sẽ tăng cường lợi ích — từ trao đổi chất đến tiêu hóa đến hiệu suất thể thao.",
            sections    = listOf(
                InsightSection(1, "Ngay Khi Thức Dậy Buổi Sáng",
                    "Uống một ly nước ngay sau khi thức dậy để bù nước sau 6–8 giờ không uống gì. " +
                    "Điều này khởi động quá trình trao đổi chất và giúp đào thải độc tố tích tụ qua đêm ra khỏi cơ thể."),
                InsightSection(2, "Trước Mỗi Bữa Ăn",
                    "Uống nước 20–30 phút trước khi ăn cải thiện tiêu hóa và tự nhiên giảm cảm giác đói, " +
                    "giúp kiểm soát khẩu phần ăn và quản lý lượng calo trong ngày."),
                InsightSection(3, "Trước Và Sau Khi Tập Thể Dục",
                    "Uống 300–500 ml trước khi tập và bổ sung lượng nước mất đi ngay sau đó. " +
                    "Trong khi tập luyện cường độ cao, uống 150–200 ml mỗi 15 phút để duy trì hiệu suất và ngăn ngừa chuột rút.")
            )
        ),

        InsightItem(
            title       = "Lợi Ích Của Nước Chanh",
            description = "Uống nước đúng thời điểm giúp tối đa hóa hiệu quả đối với cơ thể bạn.",
            category    = InsightCategory.WATER_DRINKING,
            coverBody   = "Nước chanh là đồ uống phổ biến và sảng khoái. Nó cũng tác động đến cơ thể bạn khi uống. " +
                          "Hãy cùng khám phá những lợi ích hàng đầu của nước chanh.",
            sections    = listOf(
                InsightSection(1, "Cải Thiện Sức Khỏe Tiêu Hóa",
                    "Chanh chứa các hợp chất kích thích sản xuất dịch tiêu hóa, có thể giúp giảm khó tiêu và đầy bụng. " +
                    "Axit citric trong chanh cũng giúp phân hủy thức ăn trong dạ dày và cải thiện hấp thu chất dinh dưỡng."),
                InsightSection(2, "Duy Trì Cân Bằng Khoáng Chất",
                    "Nước chanh giàu khoáng chất, cần thiết cho việc duy trì các chức năng cơ thể lành mạnh như " +
                    "chức năng thần kinh và cơ bắp, điều hòa huyết áp và sức khỏe xương."),
                InsightSection(3, "Cải Thiện Thị Lực",
                    "Chanh chứa hàm lượng vitamin C và chất chống oxy hóa cao, có thể giúp bảo vệ mắt khỏi tổn thương do gốc tự do. " +
                    "Uống nước chanh thường xuyên cũng có thể giúp giảm nguy cơ thoái hóa điểm vàng liên quan đến tuổi tác."),
                InsightSection(4, "Làm Mềm Mịn Da",
                    "Vitamin C trong chanh giúp tăng cường sản xuất collagen, có thể làm cho da trông mịn màng và săn chắc hơn. " +
                    "Uống nước chanh cũng giúp cấp nước cho da và cải thiện diện mạo tổng thể."),
                InsightSection(5, "Hỗ Trợ Sức Khỏe Gan",
                    "Các hợp chất trong chanh có thể giúp giải độc gan và cải thiện chức năng tổng thể. " +
                    "Uống nước chanh thường xuyên có thể giúp giảm nguy cơ bệnh gan và các vấn đề liên quan đến gan."),
                InsightSection(6, "Tăng Cường Trao Đổi Chất",
                    "Axit citric trong chanh đã được chứng minh là kích thích sản xuất các enzyme tham gia vào quá trình phân hủy chất béo. " +
                    "Điều này có thể giúp cơ thể đốt cháy calo hiệu quả hơn, giúp duy trì cân nặng lành mạnh dễ dàng hơn."),
                InsightSection(7, "Giảm Viêm",
                    "Chanh có đặc tính chống viêm có thể giúp giảm viêm trong cơ thể. " +
                    "Viêm có liên quan đến nhiều vấn đề sức khỏe, bao gồm viêm khớp, bệnh tim và ung thư. Uống nước chanh thường xuyên có thể giúp giảm viêm và cải thiện sức khỏe tổng thể."),
                InsightSection(8, "Duy Trì Cân Bằng pH",
                    "Mặc dù có vị chua, chanh có tác dụng kiềm hóa đối với cơ thể. " +
                    "Uống nước chanh có thể giúp trung hòa lượng axit dư thừa trong cơ thể và duy trì cân bằng pH lành mạnh."),
                InsightSection(9, "Giảm Thèm Cà Phê",
                    "Nước chanh có thể cung cấp năng lượng tự nhiên mà không cần caffein. " +
                    "Uống nước chanh vào buổi sáng có thể giúp kích thích cơ thể và tinh thần, mang lại nguồn năng lượng tự nhiên để bắt đầu ngày mới."),
                InsightSection(10, " ",
                    "Bằng cách uống nước chanh, bạn có thể thưởng thức một thức uống sảng khoái và tốt cho sức khỏe giúp bạn duy trì đủ nước. " +
                    "Thêm nước chanh vào thói quen hàng ngày là một cách đơn giản nhưng hiệu quả để nâng cao sức khỏe và sự khỏe mạnh tổng thể.")
            )
        ),

        InsightItem(
            title       = "Hydrat Hóa & Làn Da Sáng Đẹp",
            description = "Thay thế đồ uống bằng nước có thể cải thiện rõ rệt độ sáng của da.",
            category    = InsightCategory.BEAUTY,
            coverBody   = "Da là cơ quan lớn nhất trong cơ thể — và là một trong những cơ quan đầu tiên cho thấy tác động của mất nước. " +
                          "Khám phá cách nước biến đổi làn da của bạn từ bên trong.",
            sections    = listOf(
                InsightSection(1, "Nước Như Chất Làm Sạch Tự Nhiên",
                    "Uống đủ nước giúp đào thải các độc tố mà nếu không sẽ được bài tiết qua da dưới dạng mụn hoặc da xỉn màu. " +
                    "Cơ thể được hydrat hóa tốt tạo ra làn da sạch hơn, rõ ràng hơn từ bên trong."),
                InsightSection(2, "Duy Trì Độ Đàn Hồi Của Da",
                    "Nước giữ cho các tế bào da căng và linh hoạt. Da mất nước mất đi độ đàn hồi, " +
                    "làm cho các nếp nhăn nhìn rõ hơn. Dưỡng ẩm nhất quán là một trong những chiến lược chống lão hóa hiệu quả nhất."),
                InsightSection(3, "Thay Thế Đồ Uống Có Đường",
                    "Thay thế nước ngọt và nước ép bằng nước giúp giảm lượng đường nạp vào, trực tiếp giảm viêm và mụn trứng cá. " +
                    "Nhiều người thấy da sáng hơn chỉ trong 2–4 tuần sau khi chuyển đổi.")
            )
        ),

        InsightItem(
            title       = "Nước Cho Mái Tóc Khỏe Mạnh",
            description = "Giữ đủ nước tăng cường sức khỏe tóc từ bên trong, giảm gãy rụng và thúc đẩy mọc tóc.",
            category    = InsightCategory.BEAUTY,
            coverBody   = "Mái tóc đẹp bắt đầu từ bên trong. Độ ẩm mà tóc cần để duy trì chắc khỏe, bóng mượt và dày dặn " +
                          "không chỉ đến từ dầu xả — mà còn từ lượng nước bạn uống.",
            sections    = listOf(
                InsightSection(1, "Độ Ẩm Đến Được Da Đầu",
                    "Da đầu cần độ ẩm để sản xuất dầu tự nhiên bao bọc và bảo vệ từng sợi tóc. " +
                    "Mất nước dẫn đến da đầu khô, bong tróc và nang tóc yếu hơn, dễ rụng hơn."),
                InsightSection(2, "Giảm Gãy Rụng",
                    "Sợi tóc có khoảng 25% là nước. Khi lượng nước bên trong thấp, tóc trở nên giòn và dễ gãy. " +
                    "Uống đủ nước duy trì sự cân bằng độ ẩm bên trong từng sợi tóc."),
                InsightSection(3, "Thúc Đẩy Mọc Tóc",
                    "Nang tóc cần nguồn dinh dưỡng ổn định được mang theo máu. " +
                    "Hydrat hóa đúng cách đảm bảo tuần hoàn máu hiệu quả đến da đầu, cung cấp vitamin và khoáng chất cần thiết cho sự phát triển tóc khỏe mạnh và nhanh hơn.")
            )
        ),

        InsightItem(
            title       = "Nghi Lễ Hydrat Hóa Buổi Sáng",
            description = "Bắt đầu ngày mới với một ly nước khởi động quá trình trao đổi chất và sự tập trung tinh thần.",
            category    = InsightCategory.SELF_CARE,
            coverBody   = "Cách bạn bắt đầu buổi sáng quyết định cả ngày của bạn. Một nghi lễ hydrat hóa đơn giản trước bất cứ điều gì khác " +
                          "có thể làm sắc nét tâm trí, cung cấp năng lượng cho cơ thể và xây dựng một thói quen lành mạnh lâu dài.",
            sections    = listOf(
                InsightSection(1, "Tại Sao Nước Buổi Sáng Quan Trọng",
                    "Sau giấc ngủ, cơ thể bạn đã không có nước trong nhiều giờ. Máu trở nên đặc hơn một chút, " +
                    "quá trình trao đổi chất chậm lại và não kém tỉnh táo hơn. Một ly nước ngay lập tức đảo ngược cả ba tác động này."),
                InsightSection(2, "Khởi Động Quá Trình Trao Đổi Chất",
                    "Nước lạnh hoặc nước ở nhiệt độ phòng vào buổi sáng kích hoạt hệ tiêu hóa " +
                    "và có thể tăng tốc độ trao đổi chất từ 24–30% trong tối đa 60 phút, hỗ trợ quản lý cân nặng lành mạnh theo thời gian."),
                InsightSection(3, "Xây Dựng Thói Quen",
                    "Đặt một ly nước trên bàn ngủ vào tối hôm trước. Uống trước khi kiểm tra điện thoại. " +
                    "Vòng lặp gợi ý-thói quen-phần thưởng đơn giản này làm cho việc hydrat hóa buổi sáng trở nên dễ dàng sau hai tuần.")
            )
        ),

        InsightItem(
            title       = "Thói Quen Uống Nước Có Ý Thức",
            description = "Uống từng ngụm nhỏ một cách nhất quán thay vì tu ào một lúc hỗ trợ hấp thụ tốt hơn.",
            category    = InsightCategory.SELF_CARE,
            coverBody   = "Chú ý đến cách và thời điểm bạn uống nước biến một nhiệm vụ tẻ nhạt thành một hình thức tự chăm sóc. " +
                          "Những thay đổi nhỏ trong nhận thức dẫn đến kết quả hydrat hóa tốt hơn đáng kể.",
            sections    = listOf(
                InsightSection(1, "Nhấm Từng Ngụm, Đừng Tu Ào",
                    "Uống từng ngụm nhỏ, có ý thức cho phép ruột non hấp thụ nước dần dần thay vì chuyển thẳng vào bàng quang. " +
                    "Hãy uống từng ngụm nhỏ trong 10–15 phút mỗi ly."),
                InsightSection(2, "Lắng Nghe Cơ Thể",
                    "Chú ý màu sắc nước tiểu — màu vàng nhạt nghĩa là đủ nước; vàng đậm báo hiệu thiếu nước. " +
                    "Sử dụng vòng phản hồi đơn giản này để điều chỉnh lượng nước uống trong ngày mà không cần đếm chính xác."),
                InsightSection(3, "Làm Cho Nước Ngon Hơn",
                    "Thêm lát chanh, dưa leo hoặc bạc hà vào nước lọc để cải thiện hương vị mà không thêm calo hoặc đường đáng kể. " +
                    "Khi nước ngon hơn, bạn tự nhiên uống nhiều hơn mỗi ngày.")
            )
        ),

        InsightItem(
            title       = "Kế Hoạch Hydrat Hóa Cho Thể Dục",
            description = "Uống 500 ml trước khi tập 2 tiếng và tiếp tục uống trong khi tập.",
            category    = InsightCategory.HEALTH,
            coverBody   = "Dù bạn đang luyện tập cho marathon hay chỉ đi bộ hàng ngày, hydrat hóa là biến số hiệu suất quan trọng nhất dưới sự kiểm soát của bạn. " +
                          "Đây là cách sử dụng nó một cách chiến lược.",
            sections    = listOf(
                InsightSection(1, "Hydrat Hóa Trước Khi Tập",
                    "Uống 400–600 ml nước 2 tiếng trước khi tập và thêm 200 ml 15 phút trước khi bắt đầu. " +
                    "Điều này nạp trước cho cơ bắp và giảm nguy cơ mệt mỏi sớm và chuột rút."),
                InsightSection(2, "Trong Khi Tập",
                    "Nhắm tới 150–250 ml mỗi 15–20 phút trong các hoạt động cường độ vừa. " +
                    "Đối với các buổi tập kéo dài hơn 60 phút hoặc trong điều kiện nóng, hãy cân nhắc đồ uống điện giải để bù đắp natri và kali mất qua mồ hôi."),
                InsightSection(3, "Phục Hồi Sau Khi Tập",
                    "Cân nặng của bạn trước và sau khi tập. Đối với mỗi kg bị mất, uống 1,5 lít trong vài giờ tiếp theo. " +
                    "Tái hydrat hóa đẩy nhanh phục hồi cơ bắp và giảm đáng kể cơn đau ngày hôm sau.")
            )
        ),

        InsightItem(
            title       = "Uống Nước Lúc Bụng Đói",
            description = "Uống nước trước bữa ăn hỗ trợ tiêu hóa và giúp kiểm soát khẩu phần ăn.",
            category    = InsightCategory.HEALTH,
            coverBody   = "Thực hành sức khỏe của Nhật Bản về việc uống nước đầu tiên vào buổi sáng khi bụng đói " +
                          "đã được liên kết với việc cải thiện tiêu hóa, quản lý cân nặng và sức sống tổng thể.",
            sections    = listOf(
                InsightSection(1, "Kích Hoạt Tiêu Hóa",
                    "Nước khi bụng đói kích thích niêm mạc dạ dày sản xuất các enzyme tiêu hóa, " +
                    "chuẩn bị cơ thể xử lý bữa ăn sắp tới hiệu quả hơn với ít đầy bụng hơn."),
                InsightSection(2, "Kiểm Soát Khẩu Phần Ăn",
                    "Uống 250–350 ml 30 phút trước bữa ăn có thể giảm lượng calo nạp vào bữa ăn đó 13–15%, theo nghiên cứu. " +
                    "Nước tạo cảm giác no giúp giảm cơn đói."),
                InsightSection(3, "Cải Thiện Hấp Thu Chất Dinh Dưỡng",
                    "Niêm mạc ruột được hydrat hóa cho phép vitamin và khoáng chất từ thức ăn đi vào máu hiệu quả hơn. " +
                    "Bắt đầu bữa ăn sau khi uống nước là cách đơn giản để tận dụng tối đa thực phẩm bạn ăn.")
            )
        ),

        InsightItem(
            title       = "Bảo Vệ Tim Mạch",
            description = "Giữ đủ nước giúp tim bơm máu hiệu quả hơn.",
            category    = InsightCategory.CARDIOVASCULAR,
            coverBody   = "Tim bạn đập hơn 100.000 lần mỗi ngày để giữ cho bạn sống. " +
                          "Hãy cho nó sự hỗ trợ xứng đáng — bắt đầu với một trong những công cụ mạnh mẽ và thường bị bỏ qua nhất: hydrat hóa đầy đủ.",
            sections    = listOf(
                InsightSection(1, "Hydrat Hóa Hỗ Trợ Tim Như Thế Nào",
                    "Máu có khoảng 90% là nước. Khi lượng nước giảm, máu đặc lại, khiến tim phải làm việc nhiều hơn để bơm máu qua các động mạch và tĩnh mạch. " +
                    "Giữ đủ nước giúp độ nhớt máu ở trong khoảng tối ưu."),
                InsightSection(2, "Giảm Gánh Nặng Cho Tim",
                    "Các nghiên cứu cho thấy những người uống từ năm ly nước hoặc nhiều hơn mỗi ngày có nguy cơ tử vong do bệnh tim mạch vành thấp hơn đáng kể " +
                    "so với những người uống hai ly hoặc ít hơn. Ngay cả những tăng nhỏ cũng có ý nghĩa."),
                InsightSection(3, "Thói Quen Hàng Ngày Giúp Ích",
                    "Phân bố lượng nước uống đều trong ngày thay vì uống nhiều một lúc. " +
                    "Cách tiếp cận ổn định này giúp duy trì thể tích máu ổn định và giảm các đỉnh gánh nặng cho cơ tim.")
            )
        ),

        InsightItem(
            title       = "Huyết Áp & Hydrat Hóa",
            description = "Mất nước có thể làm tăng huyết áp. Uống nước nhất quán giúp duy trì huyết áp lành mạnh.",
            category    = InsightCategory.CARDIOVASCULAR,
            coverBody   = "Huyết áp phản ứng trực tiếp với tình trạng hydrat hóa. Hiểu được mối liên hệ này cho bạn " +
                          "một công cụ mạnh mẽ, không dùng thuốc để duy trì sức khỏe tim mạch mỗi ngày.",
            sections    = listOf(
                InsightSection(1, "Mất Nước Làm Tăng Huyết Áp",
                    "Khi mức chất lỏng giảm, cơ thể tiết ra vasopressin, một hormone co các mạch máu để bảo tồn nước. " +
                    "Mạch máu hẹp hơn có nghĩa là áp suất cao hơn. Uống nước nhất quán ngăn ngừa phản ứng này."),
                InsightSection(2, "Mối Liên Hệ Với Natri",
                    "Natri dư thừa hút nước ra khỏi tế bào và mạch máu, cô đặc máu và làm tăng huyết áp. " +
                    "Uống đủ nước giúp đào thải natri dư thừa qua thận, tự nhiên hỗ trợ các chỉ số lành mạnh hơn."),
                InsightSection(3, "Theo Dõi Lượng Nước Uống",
                    "Nếu bạn có huyết áp cao, theo dõi lượng nước uống hàng ngày quan trọng không kém theo dõi natri. " +
                    "Nhắm tới 30 ml mỗi kg trọng lượng cơ thể mỗi ngày làm mức cơ bản, và tham khảo ý kiến bác sĩ để có hướng dẫn cá nhân.")
            )
        ),

        InsightItem(
            title       = "Lợi Ích Tim Mạch",
            description = "Hydrat hóa thường xuyên giảm nguy cơ huyết khối và hỗ trợ tuần hoàn lành mạnh.",
            category    = InsightCategory.CARDIOVASCULAR,
            coverBody   = "Những lợi ích lâu dài của việc giữ đủ nước nhất quán vượt xa việc giải tỏa cơn khát. " +
                          "Toàn bộ hệ thống tim mạch của bạn — từ mao mạch đến chính trái tim — hoạt động tốt hơn khi bạn uống đủ.",
            sections    = listOf(
                InsightSection(1, "Ngăn Ngừa Huyết Khối",
                    "Hydrat hóa đầy đủ giúp các tế bào máu không bị dính vào nhau, giảm đáng kể nguy cơ huyết khối nguy hiểm. " +
                    "Máu mất nước có nhiều khả năng đông lại hơn, có thể dẫn đến đột quỵ hoặc huyết khối tĩnh mạch sâu."),
                InsightSection(2, "Hỗ Trợ Tuần Hoàn Lành Mạnh",
                    "Nước giúp duy trì thể tích và tính linh động của máu, cho phép máu vận chuyển oxy và chất dinh dưỡng đến mọi mô một cách hiệu quả. " +
                    "Tuần hoàn tốt có nghĩa là nhiều năng lượng hơn, phục hồi nhanh hơn và chức năng cơ quan tốt hơn."),
                InsightSection(3, "Sức Khỏe Tim Dài Hạn",
                    "Nhiều thập kỷ nghiên cứu xác nhận rằng những người duy trì thói quen hydrat hóa nhất quán suốt đời " +
                    "có tỷ lệ cao huyết áp, suy tim và đột quỵ thấp hơn. Nước là loại thuốc tim mạch đơn giản nhất có sẵn.")
            )
        )
    )
}
