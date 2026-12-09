package com.example.data

import com.example.model.CurriculumFlashcard
import com.example.model.ExerciseQuestion
import com.example.model.KnowledgeTopic
import com.example.model.SchoolLevel
import com.example.model.Subject

object HumanitiesCurriculumData {

    val topics: List<KnowledgeTopic> = listOf(
        // ==================== TIẾNG ANH ====================
        KnowledgeTopic(
            id = "eng_c1_1",
            subject = Subject.ENGLISH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 1–3",
            gradeRange = 1..3,
            title = "Động từ To Be (am / is / are) & Số đếm",
            summary = "Cách chia động từ To Be theo chủ ngữ và mẫu câu giới thiệu bản thân cơ bản.",
            keyPoints = listOf(
                "I + am (I'm); He / She / It / Danh từ số ít + is.",
                "You / We / They / Danh từ số nhiều + are.",
                "Câu hỏi nghi vấn: Đảo am / is / are lên đầu câu (Are you a student?).",
                "Mạo từ a / an: Dùng 'an' trước nguyên âm (u, e, o, a, i), vd: an apple.",
                "Số nhiều thêm -s/-es: one book → two books."
            ),
            example = "I am nine years old. She is my friend. They are in the classroom.",
            tip = "Mẹo nhớ nguyên âm dùng 'an': ghép 5 chữ cái thành từ 'UỂ OẢI' (U, E, O, A, I)!"
        ),
        KnowledgeTopic(
            id = "eng_c1_2",
            subject = Subject.ENGLISH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 4–5",
            gradeRange = 4..5,
            title = "Hiện tại đơn & Hiện tại tiếp diễn",
            summary = "Diễn tả thói quen hằng ngày và hành động đang xảy ra ngay lúc nói.",
            keyPoints = listOf(
                "Hiện tại đơn (Present Simple): S + V(s/es). Ngôi He/She/It thêm -s/-es.",
                "Dấu hiệu Hiện tại đơn: always, usually, often, every day.",
                "Hiện tại tiếp diễn (Present Continuous): S + am/is/are + V-ing.",
                "Dấu hiệu Hiện tại tiếp diễn: now, right now, at the moment, Look!",
                "Phủ định Hiện tại đơn dùng don't / doesn't + V nguyên mẫu."
            ),
            example = "She goes to school every morning, and right now she is reading a book.",
            tip = "Thấy 'Look!' hoặc 'Listen!' ở đầu câu là dấu hiệu của thì Hiện tại tiếp diễn!"
        ),
        KnowledgeTopic(
            id = "eng_c2_1",
            subject = Subject.ENGLISH,
            level = SchoolLevel.CAP_2,
            gradeRange = 6..9,
            gradeLabel = "Lớp 6–9",
            title = "Quá khứ đơn, Hiện tại hoàn thành & Câu bị động",
            summary = "Ba điểm ngữ pháp trọng tâm xuyên suốt bậc THCS và luyện thi vào lớp 10.",
            keyPoints = listOf(
                "Quá khứ đơn: S + V2/ed (yesterday, last week, ago). Phủ định: didn't + V₀.",
                "Hiện tại hoàn thành: S + have/has + V3/ed (since, for, already, yet, ever).",
                "Câu bị động (Passive Voice): S + be + V3/ed (+ by O).",
                "So sánh hơn: tính từ ngắn + -er + than; more + tính từ dài + than.",
                "Câu điều kiện loại 1 (có thật): If + S + V(hiện tại), S + will + V₀."
            ),
            example = "This school was built in 2010. (Ngôi trường này được xây dựng vào năm 2010.)",
            tip = "Nhớ: 'since' + mốc thời gian (since 2020), còn 'for' + khoảng thời gian (for 3 years)."
        ),
        KnowledgeTopic(
            id = "eng_c3_1",
            subject = Subject.ENGLISH,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 10–12",
            gradeRange = 10..12,
            title = "Câu điều kiện loại 2–3, Mệnh đề quan hệ & Đảo ngữ",
            summary = "Cấu trúc nâng cao phục vụ viết luận và kỳ thi tốt nghiệp THPT.",
            keyPoints = listOf(
                "Điều kiện loại 2 (trái hiện tại): If + S + V2/were, S + would/could + V₀.",
                "Điều kiện loại 3 (trái quá khứ): If + S + had + V3, S + would have + V3.",
                "Mệnh đề quan hệ: who (người), which (vật), whose (sở hữu), where (nơi chốn). Không dùng 'that' sau dấu phẩy.",
                "Đảo ngữ phủ định: Never / Hardly / Not only + trợ động từ + S + V.",
                "Câu tường thuật: lùi 1 thì và đổi trạng từ thời gian (now → then, tomorrow → the next day)."
            ),
            example = "If I had studied harder yesterday, I would have passed the test easily.",
            tip = "Trong mệnh đề điều kiện loại 2, dùng 'were' cho mọi ngôi (If I were you...)."
        ),

        // ==================== NGỮ VĂN ====================
        KnowledgeTopic(
            id = "lit_c1_1",
            subject = Subject.LITERATURE,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 1–5",
            gradeRange = 1..5,
            title = "Từ loại, So sánh – Nhân hóa & Viết đoạn văn",
            summary = "Phân biệt danh từ, động từ, tính từ và làm giàu câu văn bằng hình ảnh so sánh, nhân hóa.",
            keyPoints = listOf(
                "Danh từ chỉ người, vật, hiện tượng (học sinh, cây bàng, cơn mưa).",
                "Động từ chỉ hoạt động, trạng thái (chạy, đọc, suy nghĩ).",
                "Tính từ chỉ đặc điểm, tính chất (xanh biếc, hiền hậu, chăm chỉ).",
                "So sánh: đối chiếu sự vật này với sự vật khác có nét tương đồng (như, tựa, là).",
                "Nhân hóa: gọi hoặc tả vật bằng từ ngữ vốn dùng cho con người (ông mặt trời thức dậy)."
            ),
            example = "Những giọt sương mai long lanh như những hạt ngọc nhỏ đậu trên lá sen.",
            tip = "Mở bài đoạn văn tả cảnh nên nêu tên cảnh vật, thời gian và ấn tượng chung đầu tiên!"
        ),
        KnowledgeTopic(
            id = "lit_c2_1",
            subject = Subject.LITERATURE,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 6–9",
            gradeRange = 6..9,
            title = "Biện pháp tu từ & Cấu trúc bài Nghị luận",
            summary = "Ẩn dụ, hoán dụ, điệp ngữ và cách lập luận bài văn nghị luận xã hội – văn học.",
            keyPoints = listOf(
                "Ẩn dụ: gọi tên sự vật này bằng tên sự vật khác dựa trên nét TƯƠNG ĐỒNG.",
                "Hoán dụ: gọi tên sự vật này bằng tên sự vật khác dựa trên quan hệ GẦN GŨI (bộ phận – toàn thể).",
                "Điệp ngữ: lặp lại từ/cụm từ để nhấn mạnh cảm xúc và tạo nhịp điệu.",
                "Đoạn văn nghị luận xã hội: Giải thích → Phân tích & Dẫn chứng → Phản đề → Bài học.",
                "Văn học trung đại nổi bật: Truyện Kiều (Nguyễn Du), Chuyện người con gái Nam Xương."
            ),
            example = "'Áo chàm đưa buổi phân ly' (Việt Bắc) dùng hoán dụ 'áo chàm' để chỉ đồng bào Việt Bắc.",
            tip = "Phân biệt nhanh: Ẩn dụ dựa vào GIỐNG NHAU; Hoán dụ dựa vào ĐI LIỀN VỚI NHAU."
        ),
        KnowledgeTopic(
            id = "lit_c3_1",
            subject = Subject.LITERATURE,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 10–12",
            gradeRange = 10..12,
            title = "Phong cách ngôn ngữ & Phân tích tác phẩm THPT",
            summary = "Các phong cách ngôn ngữ, thao tác lập luận và tác phẩm trọng tâm văn học hiện đại.",
            keyPoints = listOf(
                "6 phong cách ngôn ngữ: Sinh hoạt, Nghệ thuật, Báo chí, Chính luận, Hành chính, Khoa học.",
                "6 thao tác lập luận: Giải thích, Phân tích, Chứng minh, So sánh, Bình luận, Bác bỏ.",
                "Thơ kháng chiến tiêu biểu: Tây Tiến (Quang Dũng), Việt Bắc (Tố Hữu), Sóng (Xuân Quỳnh), Đất Nước (Nguyễn Khoa Điềm).",
                "Truyện & Ký: Vợ nhặt (Kim Lân), Rừng xà nu (Nguyễn Trung Thành), Chiếc thuyền ngoài xa (Nguyễn Minh Châu).",
                "Khi phân tích thơ luôn kết hợp song song NỘI DUNG và NGHỆ THUẬT."
            ),
            example = "Hình tượng 'Sóng' của Xuân Quỳnh song hành với 'Em' để thể hiện khát vọng tình yêu thủy chung, vĩnh cửu.",
            tip = "Luôn trích dẫn chính xác câu thơ/chi tiết đắt giá trong bài nghị luận văn học!"
        ),

        // ==================== LỊCH SỬ ====================
        KnowledgeTopic(
            id = "hist_c1_1",
            subject = Subject.HISTORY,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 4–5",
            gradeRange = 1..5,
            title = "Buổi đầu dựng nước & Chiến thắng Bạch Đằng 938",
            summary = "Thời đại Hùng Vương, Hai Bà Trưng và chiến công chấm dứt hơn 1000 năm Bắc thuộc.",
            keyPoints = listOf(
                "Nhà nước đầu tiên của nước ta là Văn Lang (các vua Hùng), tiếp theo là Âu Lạc (An Dương Vương).",
                "Năm 40: Hai Bà Trưng phất cờ khởi nghĩa ở Hát Môn chống quân Đông Hán.",
                "Năm 938: Ngô Quyền dùng trận địa cọc gỗ đánh tan quân Nam Hán trên sông Bạch Đằng.",
                "Năm 1010: Lý Công Uẩn dời đô từ Hoa Lư về Thăng Long (Hà Nội ngày nay).",
                "Thế kỷ XIII: Quân dân nhà Trần 3 lần chiến thắng quân xâm lược Mông – Nguyên."
            ),
            example = "Chiến thắng Bạch Đằng năm 938 mở ra kỷ nguyên độc lập, tự chủ lâu dài cho dân tộc Việt Nam.",
            tip = "Ghi nhớ các mốc tròn: 40 (Hai Bà Trưng), 938 (Ngô Quyền), 1010 (Dời đô Thăng Long)."
        ),
        KnowledgeTopic(
            id = "hist_c2_1",
            subject = Subject.HISTORY,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 6–9",
            gradeRange = 6..9,
            title = "Đại Việt thời Lê sơ – Quang Trung & Lịch sử Cận đại",
            summary = "Từ chiến thắng Lam Sơn, Ngọc Hồi – Đống Đa đến phong trào Cần Vương và thành lập Đảng.",
            keyPoints = listOf(
                "Năm 1428: Lê Lợi đánh thắng quân Minh, lập triều Lê sơ, ban hành Bộ luật Hồng Đức.",
                "Xuân Kỷ Dậu 1789: Hoàng đế Quang Trung (Nguyễn Huệ) đại phá 29 vạn quân Thanh.",
                "Năm 1858: Thực dân Pháp nổ súng xâm lược nước ta tại bán đảo Sơn Trà (Đà Nẵng).",
                "Ngày 5/6/1911: Nguyễn Tất Thành ra đi tìm đường cứu nước tại bến cảng Nhà Rồng.",
                "Ngày 3/2/1930: Đảng Cộng sản Việt Nam được thành lập tại Hương Cảng."
            ),
            example = "Chiến thắng Ngọc Hồi – Đống Đa (mùng 5 Tết Kỷ Dậu 1789) bảo vệ vững chắc nền độc lập đất nước.",
            tip = "Liên kết sự kiện theo trục thời gian giúp nhớ lâu mà không bị nhầm năm!"
        ),
        KnowledgeTopic(
            id = "hist_c3_1",
            subject = Subject.HISTORY,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 10–12",
            gradeRange = 10..12,
            title = "Cách mạng tháng Tám 1945, Điện Biên Phủ 1954 & 1975",
            summary = "Những bước ngoặt vĩ đại trong lịch sử Việt Nam hiện đại và trật tự thế giới sau 1945.",
            keyPoints = listOf(
                "Ngày 2/9/1945: Chủ tịch Hồ Chí Minh đọc Tuyên ngôn Độc lập tại Quảng trường Ba Đình.",
                "Ngày 7/5/1954: Chiến thắng Điện Biên Phủ 'lừng lẫy năm châu, chấn động địa cầu', dẫn tới Hiệp định Giơ-ne-vơ.",
                "Ngày 27/1/1973: Ký Hiệp định Pa-ri về chấm dứt chiến tranh, lập lại hòa bình ở Việt Nam.",
                "Ngày 30/4/1975: Chiến dịch Hồ Chí Minh toàn thắng, giải phóng hoàn toàn miền Nam, thống nhất đất nước.",
                "Năm 1986: Đại hội VI đề ra đường lối Đổi mới đất nước."
            ),
            example = "Cách mạng tháng Tám năm 1945 chỉ diễn ra trong 15 ngày nhưng đã lập nên nước Việt Nam Dân chủ Cộng hòa.",
            tip = "Nhớ cặp đôi chiến dịch và hiệp định: Điện Biên Phủ (1954) → Giơ-ne-vơ; Điện Biên Phủ trên không (1972) → Pa-ri (1973)."
        ),

        // ==================== ĐỊA LÝ ====================
        KnowledgeTopic(
            id = "geo_c1_1",
            subject = Subject.GEOGRAPHY,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 4–5",
            gradeRange = 1..5,
            title = "Bản đồ, Địa hình & Biển đảo Việt Nam",
            summary = "Cách đọc bản đồ, đặc điểm vùng núi – đồng bằng và vùng biển Việt Nam.",
            keyPoints = listOf(
                "4 hướng chính trên bản đồ: Bắc (trên), Nam (dưới), Đông (phải), Tây (trái).",
                "Việt Nam nằm ở khu vực Đông Nam Á, có 3/4 diện tích là đồi núi và 1/4 là đồng bằng.",
                "Hai đồng bằng lớn nhất: Đồng bằng Bắc Bộ (sông Hồng) và Đồng bằng Nam Bộ (sông Cửu Long).",
                "Đỉnh núi cao nhất Việt Nam và Đông Dương: Phan-xi-păng (3.143 m, dãy Hoàng Liên Sơn).",
                "Hai quần đảo xa bờ thiêng liêng của Tổ quốc: Hoàng Sa (Đà Nẵng) và Trường Sa (Khánh Hòa)."
            ),
            example = "Đồng bằng sông Cửu Long là vựa lúa lớn nhất cả nước nhờ đất phù sa màu mỡ và mạng lưới kênh rạch chằng chịt.",
            tip = "Nhìn bảng chú giải và tỉ lệ bản đồ trước khi đọc ký hiệu địa lý!"
        ),
        KnowledgeTopic(
            id = "geo_c2_1",
            subject = Subject.GEOGRAPHY,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 6–9",
            gradeRange = 6..9,
            title = "Tọa độ địa lý, Khí hậu nhiệt đới ẩm gió mùa & 7 vùng kinh tế",
            summary = "Cấu trúc Trái Đất, khí hậu Việt Nam và thế mạnh 7 vùng kinh tế – xã hội.",
            keyPoints = listOf(
                "Kinh tuyến nối cực Bắc với cực Nam; Vĩ tuyến là các vòng tròn song song với Xích đạo.",
                "Khí hậu Việt Nam: Nhiệt đới ẩm gió mùa, có 2 mùa gió chính (Đông Bắc lạnh khô và Tây Nam nóng ẩm).",
                "Nước ta có 7 vùng kinh tế, nổi bật là Đồng bằng sông Hồng, Đông Nam Bộ và ĐBSCL.",
                "Tây Nguyên có đất đỏ bazan màu mỡ, dẫn đầu cả nước về cây công nghiệp lâu năm (cà phê, cao su).",
                "Đông Nam Bộ dẫn đầu cả nước về giá trị sản xuất công nghiệp và thu hút đầu tư."
            ),
            example = "Miền Bắc nước ta có một mùa đông lạnh do chịu ảnh hưởng trực tiếp của gió mùa Đông Bắc.",
            tip = "Nhớ trục vĩ độ: càng gần Xích đạo (0°) thì nhiệt độ trung bình năm càng cao!"
        ),
        KnowledgeTopic(
            id = "geo_c3_1",
            subject = Subject.GEOGRAPHY,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 10–12",
            gradeRange = 10..12,
            title = "Địa lý tự nhiên – Kinh tế Việt Nam & Xu hướng chuyển dịch",
            summary = "Thiên nhiên phân hóa đa dạng, chuyển dịch cơ cấu ngành và sử dụng Atlat Địa lý.",
            keyPoints = listOf(
                "Thiên nhiên Việt Nam phân hóa theo Bắc – Nam, Đông – Tây và theo độ cao (3 đai cao).",
                "Chuyển dịch cơ cấu kinh tế theo hướng: giảm tỉ trọng Nông-Lâm-Ngư nghiệp, tăng Công nghiệp – Xây dựng và Dịch vụ.",
                "Mật độ dân số cao tập trung ở đồng bằng và ven biển; thưa thớt ở miền núi.",
                "Ngành thủy sản phát triển mạnh cả khai thác và nuôi trồng (tôm, cá tra ở ĐBSCL).",
                "Giao thông vận tải đường bộ và đường biển đóng vai trò huyết mạch trong xuất nhập khẩu."
            ),
            example = "Ranh giới tự nhiên chia cắt khí hậu giữa miền Bắc và miền Nam là dãy núi Bạch Mã (vĩ tuyến 16°B).",
            tip = "Khi làm bài tập Địa lý 12, luôn đọc kỹ đơn vị (nghìn tấn, triệu người, %) của bảng số liệu!"
        ),
    )

    val flashcards: List<CurriculumFlashcard> = listOf(
        // Tiếng Anh
        CurriculumFlashcard("eng_g3_fc1", Subject.ENGLISH, SchoolLevel.CAP_1, 3, "Khi nào dùng 'am', 'is', 'are'?", "I + am\nHe / She / It / Số ít + is\nYou / We / They / Số nhiều + are", "Động từ To Be"),
        CurriculumFlashcard("eng_g5_fc1", Subject.ENGLISH, SchoolLevel.CAP_1, 5, "Phân biệt Hiện tại đơn và Hiện tại tiếp diễn?", "HTĐ: S + V(s/es) (thói quen: every day, always)\nHTTD: S + am/is/are + V-ing (đang làm: now, right now)", "Chú ý trạng từ thời gian"),
        CurriculumFlashcard("eng_g8_fc1", Subject.ENGLISH, SchoolLevel.CAP_2, 8, "Cấu trúc câu Bị động (Passive Voice)?", "S + be (chia theo thì) + V3/ed (+ by O)\nVí dụ: The cake was made by my mom.", "Luôn có be + V3/ed"),
        CurriculumFlashcard("eng_g9_fc1", Subject.ENGLISH, SchoolLevel.CAP_2, 9, "Phân biệt 'since' và 'for' trong Hiện tại hoàn thành?", "since + mốc thời gian (since 2022, since Monday)\nfor + khoảng thời gian (for 2 hours, for 5 years)", "Mốc vs Khoảng"),
        CurriculumFlashcard("eng_g11_fc1", Subject.ENGLISH, SchoolLevel.CAP_3, 11, "Cấu trúc Câu điều kiện loại 2 và loại 3?", "Loại 2 (trái hiện tại): If + S + V2/were, S + would + V₀\nLoại 3 (trái quá khứ): If + S + had V3, S + would have V3", "Lùi thì 1 bậc"),

        // Ngữ Văn
        CurriculumFlashcard("lit_g4_fc1", Subject.LITERATURE, SchoolLevel.CAP_1, 4, "Biện pháp Nhân hóa là gì?", "Là gọi hoặc tả con vật, cây cối, đồ vật bằng những từ ngữ vốn dùng để gọi hoặc tả con người.", "Làm vật trở nên sinh động như người"),
        CurriculumFlashcard("lit_g7_fc1", Subject.LITERATURE, SchoolLevel.CAP_2, 7, "Phân biệt Ẩn dụ và Hoán dụ?", "Ẩn dụ: dựa trên nét TƯƠNG ĐỒNG (giống nhau).\nHoán dụ: dựa trên quan hệ GẦN GŨI, đi liền nhau.", "Giống nhau vs Gần gũi"),
        CurriculumFlashcard("lit_g9_fc1", Subject.LITERATURE, SchoolLevel.CAP_2, 9, "4 bước viết đoạn văn Nghị luận xã hội?", "1. Giải thích vấn đề\n2. Phân tích & nêu dẫn chứng\n3. Bàn luận mở rộng / Phản đề\n4. Bài học nhận thức & hành động", "Mở - Thân - Kết mạch lạc"),
        CurriculumFlashcard("lit_g12_fc1", Subject.LITERATURE, SchoolLevel.CAP_3, 12, "Tác giả của Tây Tiến, Việt Bắc, Sóng, Đất Nước?", "Tây Tiến: Quang Dũng\nViệt Bắc: Tố Hữu\nSóng: Xuân Quỳnh\nĐất Nước: Nguyễn Khoa Điềm", "4 bài thơ trọng tâm lớp 12"),

        // Lịch Sử
        CurriculumFlashcard("hist_g4_fc1", Subject.HISTORY, SchoolLevel.CAP_1, 4, "Năm 938 và năm 1010 gắn với sự kiện lịch sử nào?", "Năm 938: Ngô Quyền đánh thắng quân Nam Hán trên sông Bạch Đằng.\nNăm 1010: Lý Công Uẩn dời đô về Thăng Long.", "Hai mốc son lịch sử"),
        CurriculumFlashcard("hist_g8_fc1", Subject.HISTORY, SchoolLevel.CAP_2, 8, "Hoàng đế Quang Trung đại phá quân Thanh vào năm nào?", "Mùa xuân năm Kỷ Dậu 1789 (chiến thắng Ngọc Hồi – Đống Đa).", "Cuối thế kỷ XVIII"),
        CurriculumFlashcard("hist_g9_fc1", Subject.HISTORY, SchoolLevel.CAP_2, 9, "Ngày thành lập Đảng Cộng sản Việt Nam?", "Ngày 3/2/1930 tại Hương Cảng (Trung Quốc), do Nguyễn Ái Quốc chủ trì.", "Mùa xuân năm 1930"),
        CurriculumFlashcard("hist_g12_fc1", Subject.HISTORY, SchoolLevel.CAP_3, 12, "Ý nghĩa mốc 2/9/1945, 7/5/1954 và 30/4/1975?", "2/9/1945: Đọc Tuyên ngôn Độc lập.\n7/5/1954: Chiến thắng Điện Biên Phủ.\n30/4/1975: Giải phóng miền Nam, thống nhất đất nước.", "3 mốc lớn lịch sử hiện đại"),

        // Địa Lý
        CurriculumFlashcard("geo_g4_fc1", Subject.GEOGRAPHY, SchoolLevel.CAP_1, 4, "Đỉnh núi cao nhất Việt Nam và tên dãy núi?", "Đỉnh Phan-xi-păng (3.143 m) thuộc dãy Hoàng Liên Sơn.", "Được gọi là Nóc nhà Đông Dương"),
        CurriculumFlashcard("geo_g8_fc1", Subject.GEOGRAPHY, SchoolLevel.CAP_2, 8, "Đặc điểm chung của khí hậu Việt Nam?", "Khí hậu nhiệt đới ẩm gió mùa, có hai mùa gió chính: gió mùa Đông Bắc và gió mùa Tây Nam.", "Nóng ẩm, mưa nhiều theo mùa"),
        CurriculumFlashcard("geo_g9_fc1", Subject.GEOGRAPHY, SchoolLevel.CAP_2, 9, "Vùng nào dẫn đầu cả nước về cà phê và vùng nào dẫn đầu công nghiệp?", "Cà phê / cây công nghiệp lâu năm: Tây Nguyên (đất đỏ bazan).\nCông nghiệp: Đông Nam Bộ.", "Hai vùng trọng điểm phía Nam"),
        CurriculumFlashcard("geo_g12_fc1", Subject.GEOGRAPHY, SchoolLevel.CAP_3, 12, "Dãy núi nào là ranh giới khí hậu giữa miền Bắc và miền Nam?", "Dãy núi Bạch Mã (vĩ tuyến 16°B), ngăn gió mùa Đông Bắc thổi sâu vào Nam.", "Nằm giữa Huế và Đà Nẵng"),
    )

    val exercises: List<ExerciseQuestion> = listOf(
        // Tiếng Anh
        ExerciseQuestion("q_eng_1", Subject.ENGLISH, SchoolLevel.CAP_1, 3, "Chọn từ đúng điền vào chỗ trống: 'My sister ___ ten years old.'", listOf("am", "is", "are", "be"), 1, "'My sister' là ngôi thứ 3 số ít (tương đương she) nên dùng 'is'."),
        ExerciseQuestion("q_eng_2", Subject.ENGLISH, SchoolLevel.CAP_1, 5, "'Look! The children ___ football in the yard.'", listOf("play", "plays", "are playing", "played"), 2, "Có từ 'Look!' diễn tả hành động đang diễn ra ngay lúc nói ⇒ dùng Hiện tại tiếp diễn 'are playing'."),
        ExerciseQuestion("q_eng_3", Subject.ENGLISH, SchoolLevel.CAP_2, 8, "'We have lived in Da Nang ___ 2018.'", listOf("for", "since", "ago", "in"), 1, "2018 là một mốc thời gian cụ thể nên dùng 'since' trong thì Hiện tại hoàn thành."),
        ExerciseQuestion("q_eng_4", Subject.ENGLISH, SchoolLevel.CAP_2, 9, "Chuyển sang bị động: 'People speak English all over the world.'", listOf("English is spoken all over the world.", "English was spoken all over the world.", "English speaks all over the world.", "English is speaking all over the world."), 0, "Câu chủ động ở Hiện tại đơn ⇒ Bị động: is/are + V3/ed ('is spoken')."),
        ExerciseQuestion("q_eng_5", Subject.ENGLISH, SchoolLevel.CAP_3, 11, "'If I ___ you, I would join the English club.'", listOf("am", "was", "were", "had been"), 2, "Câu điều kiện loại 2 diễn tả giả định không có thật ở hiện tại, dùng 'were' cho mọi ngôi."),

        // Ngữ Văn
        ExerciseQuestion("q_lit_1", Subject.LITERATURE, SchoolLevel.CAP_1, 4, "Câu văn 'Ông mặt trời thức dậy từ sớm' sử dụng biện pháp nghệ thuật nào?", listOf("So sánh", "Nhân hóa", "Điệp ngữ", "Nói quá"), 1, "Gọi mặt trời là 'Ông' và tả hành động 'thức dậy' như con người là biện pháp nhân hóa."),
        ExerciseQuestion("q_lit_2", Subject.LITERATURE, SchoolLevel.CAP_2, 7, "Trong 'Áo chàm đưa buổi phân ly', hình ảnh 'áo chàm' sử dụng phép tu từ gì?", listOf("Ẩn dụ", "Hoán dụ", "Nói giảm nói tránh", "Chơi chữ"), 1, "'Áo chàm' là trang phục đặc trưng dùng để chỉ người dân Việt Bắc — đây là phép hoán dụ."),
        ExerciseQuestion("q_lit_3", Subject.LITERATURE, SchoolLevel.CAP_2, 9, "Ai là tác giả của kiệt tác 'Truyện Kiều'?", listOf("Nguyễn Trãi", "Nguyễn Du", "Hồ Xuân Hương", "Nguyễn Đình Chiểu"), 1, "Đại thi hào Nguyễn Du là tác giả của Truyện Kiều (Đoạn trường tân thanh)."),
        ExerciseQuestion("q_lit_4", Subject.LITERATURE, SchoolLevel.CAP_3, 12, "Bài thơ 'Sóng' được sáng tác bởi nhà thơ nào?", listOf("Xuân Diệu", "Xuân Quỳnh", "Hàn Mặc Tử", "Tố Hữu"), 1, "Bài thơ 'Sóng' (1967) là kiệt tác thơ tình của nữ sĩ Xuân Quỳnh."),

        // Lịch Sử
        ExerciseQuestion("q_hist_1", Subject.HISTORY, SchoolLevel.CAP_1, 4, "Ai là người chỉ huy chiến thắng trên sông Bạch Đằng năm 938?", listOf("Lý Thường Kiệt", "Trần Hưng Đạo", "Ngô Quyền", "Lê Lợi"), 2, "Năm 938, Ngô Quyền đánh tan quân Nam Hán trên sông Bạch Đằng bằng trận địa cọc gỗ."),
        ExerciseQuestion("q_hist_2", Subject.HISTORY, SchoolLevel.CAP_2, 8, "Vua Quang Trung đại phá 29 vạn quân Thanh vào năm nào?", listOf("1785", "1789", "1428", "1858"), 1, "Mùa xuân Kỷ Dậu năm 1789, Quang Trung lãnh đạo nghĩa quân Tây Sơn đại phá quân Thanh."),
        ExerciseQuestion("q_hist_3", Subject.HISTORY, SchoolLevel.CAP_2, 9, "Nguyễn Tất Thành ra đi tìm đường cứu nước tại bến cảng Nhà Rồng vào ngày nào?", listOf("3/2/1930", "19/5/1890", "5/6/1911", "2/9/1945"), 2, "Ngày 5/6/1911, từ bến cảng Nhà Rồng, người thanh niên Nguyễn Tất Thành lên tàu ra đi tìm đường cứu nước."),
        ExerciseQuestion("q_hist_4", Subject.HISTORY, SchoolLevel.CAP_3, 12, "Chiến dịch lịch sử nào kết thúc thắng lợi cuộc kháng chiến chống Pháp ngày 7/5/1954?", listOf("Chiến dịch Biên giới", "Chiến dịch Điện Biên Phủ", "Chiến dịch Tây Nguyên", "Chiến dịch Hồ Chí Minh"), 1, "Chiến thắng Điện Biên Phủ ngày 7/5/1954 kết thúc 9 năm kháng chiến chống thực dân Pháp."),

        // Địa Lý
        ExerciseQuestion("q_geo_1", Subject.GEOGRAPHY, SchoolLevel.CAP_1, 4, "Đỉnh núi cao nhất Việt Nam là đỉnh núi nào?", listOf("Ngọc Linh", "Bà Đen", "Phan-xi-păng", "Mẫu Sơn"), 2, "Đỉnh Phan-xi-păng cao 3.143 m thuộc dãy Hoàng Liên Sơn là nóc nhà Đông Dương."),
        ExerciseQuestion("q_geo_2", Subject.GEOGRAPHY, SchoolLevel.CAP_2, 8, "Đồng bằng lớn nhất nước ta là:", listOf("Đồng bằng sông Hồng", "Đồng bằng duyên hải miền Trung", "Đồng bằng sông Cửu Long", "Đồng bằng Thanh Hóa"), 2, "Đồng bằng sông Cửu Long có diện tích khoảng 40.000 km², là đồng bằng và vựa lúa lớn nhất Việt Nam."),
        ExerciseQuestion("q_geo_3", Subject.GEOGRAPHY, SchoolLevel.CAP_2, 9, "Loại đất đặc trưng giúp Tây Nguyên dẫn đầu cả nước về trồng cà phê là:", listOf("Đất phù sa ngọt", "Đất feralit trên đá vôi", "Đất đỏ bazan", "Đất xám bạc màu"), 2, "Tây Nguyên có diện tích đất đỏ bazan màu mỡ rộng lớn rất thích hợp cho cây công nghiệp lâu năm."),
        ExerciseQuestion("q_geo_4", Subject.GEOGRAPHY, SchoolLevel.CAP_3, 12, "Ranh giới tự nhiên tạo nên sự khác biệt khí hậu giữa miền Bắc và miền Nam là:", listOf("Đèo Hải Vân - dãy Bạch Mã", "Dãy Trường Sơn Bắc", "Dãy Hoàng Liên Sơn", "Sông Gianh"), 0, "Dãy Bạch Mã (vĩ tuyến 16°B) chắn gió mùa Đông Bắc, phân chia khí hậu hai miền."),
    )
}
