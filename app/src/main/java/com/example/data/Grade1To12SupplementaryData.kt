package com.example.data

import com.example.model.CurriculumFlashcard
import com.example.model.ExerciseQuestion
import com.example.model.KnowledgeTopic
import com.example.model.SchoolLevel
import com.example.model.Subject

/**
 * Curated per-grade knowledge, flashcards, and practice exercises ensuring
 * every individual grade from Lớp 1 to Lớp 12 has dedicated, SGK-aligned content.
 */
object Grade1To12SupplementaryData {

    val topics: List<KnowledgeTopic> = listOf(
        // ==================== LỚP 1 ====================
        KnowledgeTopic(
            id = "g1_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 1",
            gradeRange = 1..1,
            title = "Lớp 1: Cộng trừ phạm vi 100 & Hình cơ bản",
            summary = "Đếm số đến 100, đặt tính cộng trừ không nhớ và nhận dạng hình vuông, hình tròn, hình tam giác.",
            keyPoints = listOf(
                "Số có 2 chữ số gồm hàng chục đứng trước, hàng đơn vị đứng sau (vd: 45 = 4 chục + 5 đơn vị).",
                "Đặt tính cộng trừ: viết các chữ số thẳng hàng đơn vị và hàng chục, tính từ phải sang trái.",
                "Đo độ dài bằng xăng-ti-mét (cm) trên thước kẻ có vạch chia từ số 0.",
                "Nhận biết hình vuông (4 cạnh bằng nhau), hình chữ nhật, hình tam giác (3 cạnh) và hình tròn.",
                "Xem đồng hồ giờ đúng: kim ngắn chỉ giờ, kim dài chỉ số 12."
            ),
            example = "Đặt tính 24 + 13: hàng đơn vị 4 + 3 = 7, hàng chục 2 + 1 = 3 ⇒ Kết quả là 37.",
            tip = "Khi cộng nhẩm trong phạm vi 20, tách số để ghép tròn 10 trước (vd: 8 + 5 = 8 + 2 + 3 = 13)."
        ),
        KnowledgeTopic(
            id = "g1_lit",
            subject = Subject.LITERATURE,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 1",
            gradeRange = 1..1,
            title = "Lớp 1: Bảng chữ cái, Ghép vần & 6 Thanh điệu",
            summary = "Nắm vững 29 chữ cái tiếng Việt, nguyên âm đôi, phụ âm ghép và quy tắc đánh dấu thanh.",
            keyPoints = listOf(
                "Tiếng Việt có 29 chữ cái và 6 thanh điệu: ngang, huyền (`), sắc (´), hỏi (ˀ), ngã (~), nặng (.).",
                "Phụ âm ghép thường gặp: ch, gh, gi, kh, ng, ngh, nh, ph, qu, th, tr.",
                "Quy tắc chính tả k/c và gh/g, ngh/ng: đi với e, ê, i thì dùng k, gh, ngh.",
                "Quy tắc đầu câu viết hoa, cuối câu kể đặt dấu chấm (.), cuối câu hỏi đặt dấu chấm hỏi (?).",
                "Đọc trơn tiếng, từ, câu ngắn và hiểu ý chính đoạn đọc 3–4 câu."
            ),
            example = "Dùng 'gh' và 'k' trước e, ê, i: ghế gỗ, kẻ bảng, ghi chép, con kiến.",
            tip = "Câu thần chú chính tả: 'Anh Kiên, chị Ghế, cô Nghé chỉ đi chơi với e, ê, i'!"
        ),

        // ==================== LỚP 2 ====================
        KnowledgeTopic(
            id = "g2_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 2",
            gradeRange = 2..2,
            title = "Lớp 2: Cộng trừ có nhớ & Bảng nhân chia 2–5",
            summary = "Cộng trừ có nhớ trong phạm vi 1000, làm quen phép nhân chia (bảng 2, 5) và đơn vị ki-lô-gam, lít.",
            keyPoints = listOf(
                "Phép cộng có nhớ: tổng hàng đơn vị từ 10 trở lên thì viết hàng đơn vị và nhớ 1 sang hàng chục.",
                "Phép nhân là tổng các số hạng bằng nhau (vd: 5 + 5 + 5 = 5 × 3 = 15).",
                "Thành phần phép nhân: Thừa số × Thừa số = Tích. Phép chia: Số bị chia : Số chia = Thương.",
                "Đơn vị đo khối lượng: ki-lô-gam (kg); đo dung tích: lít (l); độ dài: mét (m), đề-xi-mét (dm), km.",
                "1 m = 10 dm = 100 cm; 1 ngày có 24 giờ."
            ),
            example = "Có 4 đĩa, mỗi đĩa 5 quả cam ⇒ Tổng số cam là 5 × 4 = 20 quả.",
            tip = "Tìm số hạng chưa biết lấy Tổng trừ số hạng đã biết; tìm số bị trừ lấy Hiệu cộng số trừ!"
        ),
        KnowledgeTopic(
            id = "g2_lit",
            subject = Subject.LITERATURE,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 2",
            gradeRange = 2..2,
            title = "Lớp 2: Từ chỉ sự vật – hoạt động & 3 mẫu câu",
            summary = "Phân biệt từ chỉ sự vật, hoạt động, đặc điểm và đặt đúng 3 kiểu câu kể lớp 2.",
            keyPoints = listOf(
                "Từ chỉ sự vật: người, đồ vật, con vật, cây cối (bác sĩ, quyển vở, chú mèo).",
                "Từ chỉ hoạt động: chạy, nhảy, viết bài, tưới cây.",
                "Từ chỉ đặc điểm: cao lớn, chăm chỉ, đỏ thắm, tròn xoe.",
                "3 kiểu câu kể cơ bản: Ai là gì? (giới thiệu), Ai làm gì? (hoạt động), Ai thế nào? (đặc điểm).",
                "Dấu phẩy dùng để ngăn cách các bộ phận cùng chức năng trong câu."
            ),
            example = "'Bạn Lan là học sinh lớp 2A' (Ai là gì?). 'Bạn Lan đang đọc sách' (Ai làm gì?).",
            tip = "Thấy chữ 'là' nối chủ ngữ với vị ngữ thì đó là kiểu câu 'Ai là gì?'."
        ),

        // ==================== LỚP 3 ====================
        KnowledgeTopic(
            id = "g3_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 3",
            gradeRange = 3..3,
            title = "Lớp 3: Bảng cửu chương 6–9, Số La Mã & Hình chữ nhật",
            summary = "Nhân chia số có 3–4 chữ số, tính giá trị biểu thức, chu vi – diện tích hình vuông và hình chữ nhật.",
            keyPoints = listOf(
                "Thuộc lòng bảng nhân chia 6, 7, 8, 9 và quy tắc nhân chia với 1, với 0.",
                "Chu vi hình vuông = cạnh × 4; Diện tích hình vuông = cạnh × cạnh.",
                "Chu vi hình chữ nhật = (chiều dài + chiều rộng) × 2; Diện tích = chiều dài × chiều rộng.",
                "Chữ số La Mã cơ bản: I (1), V (5), X (10). Ví dụ: IV = 4, IX = 9, XII = 12.",
                "1 năm thường có 365 ngày (năm nhuận 366 ngày); tháng 2 có 28 hoặc 29 ngày."
            ),
            example = "Hình vuông cạnh 6 cm có chu vi P = 6 × 4 = 24 cm và diện tích S = 6 × 6 = 36 cm².",
            tip = "Mẹo bảng nhân 9 bằng 10 ngón tay: gập ngón thứ n, bên trái là hàng chục, bên phải là đơn vị!"
        ),

        // ==================== LỚP 4 ====================
        KnowledgeTopic(
            id = "g4_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 4",
            gradeRange = 4..4,
            title = "Lớp 4: Phân số, Trung bình cộng & Hình bình hành",
            summary = "Rút gọn, quy đồng, cộng trừ nhân chia phân số; bài toán tìm hai số khi biết tổng và hiệu.",
            keyPoints = listOf(
                "Tìm số trung bình cộng = Tổng các số : Số các số hạng.",
                "Bài toán Tổng – Hiệu: Số lớn = (Tổng + Hiệu) : 2; Số bé = (Tổng - Hiệu) : 2.",
                "Phép cộng/trừ hai phân số khác mẫu: quy đồng mẫu số rồi cộng/trừ tử số, giữ nguyên mẫu.",
                "Nhân phân số: lấy tử × tử, mẫu × mẫu. Chia phân số: nhân với phân số đảo ngược.",
                "Diện tích hình bình hành: S = đáy × chiều cao; Hình thoi: S = (tích 2 đường chéo) : 2."
            ),
            example = "Tổng 2 số là 30, hiệu là 6 ⇒ Số lớn = (30 + 6) : 2 = 18; Số bé = 18 - 6 = 12.",
            tip = "Dấu hiệu chia hết: cho 2 (tận cùng chẵn), cho 5 (tận cùng 0 hoặc 5), cho 3 và 9 (tổng các chữ số)."
        ),

        // ==================== LỚP 5 ====================
        KnowledgeTopic(
            id = "g5_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 5",
            gradeRange = 5..5,
            title = "Lớp 5: Số thập phân, Tỉ số phần trăm & Chuyển động đều",
            summary = "Phép tính số thập phân, 3 dạng toán tỉ số phần trăm và công thức quãng đường – vận tốc – thời gian.",
            keyPoints = listOf(
                "Tỉ số phần trăm của A và B: (A : B) × 100%.",
                "Vận tốc: v = s : t; Quãng đường: s = v × t; Thời gian: t = s : v.",
                "Chuyển động ngược chiều: Tổng vận tốc = v₁ + v₂; Cùng chiều đuổi nhau: Hiệu vận tốc = v₁ - v₂.",
                "Diện tích xung quanh hình hộp chữ nhật = Chu vi đáy × chiều cao.",
                "Thể tích hình lập phương cạnh a: V = a × a × a."
            ),
            example = "Ô tô đi quãng đường 120 km với vận tốc 40 km/h mất thời gian t = 120 : 40 = 3 giờ.",
            tip = "Nhớ đổi giờ và phút cẩn thận (vd: 1 giờ 30 phút = 1,5 giờ, không phải 1,3 giờ!)."
        ),

        // ==================== LỚP 6 ====================
        KnowledgeTopic(
            id = "g6_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 6",
            gradeRange = 6..6,
            title = "Lớp 6: Tập hợp, Số nguyên tố, ƯCLN – BCNN & Số nguyên",
            summary = "Phân tích thừa số nguyên tố, tìm ƯCLN – BCNN và các phép tính cộng trừ nhân chia số nguyên âm.",
            keyPoints = listOf(
                "Số nguyên tố là số tự nhiên > 1 chỉ có 2 ước là 1 và chính nó (2, 3, 5, 7, 11, 13...).",
                "ƯCLN: chọn các thừa số nguyên tố CHUNG với số mũ NHỎ NHẤT.",
                "BCNN: chọn các thừa số nguyên tố CHUNG và RIÊNG với số mũ LỚN NHẤT.",
                "Cộng hai số nguyên khác dấu: lấy giá trị tuyệt đối lớn trừ nhỏ và đặt dấu của số lớn hơn.",
                "Hình có trục đối xứng (hình thang cân, hình thoi) và hình có tâm đối xứng (hình bình hành)."
            ),
            example = "12 = 2²·3 và 18 = 2·3² ⇒ ƯCLN(12, 18) = 2·3 = 6; BCNN(12, 18) = 2²·3² = 36.",
            tip = "Số 2 là số nguyên tố chẵn duy nhất; số 0 và số 1 không phải số nguyên tố cũng không phải hợp số."
        ),
        KnowledgeTopic(
            id = "g6_eng",
            subject = Subject.ENGLISH,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 6",
            gradeRange = 6..6,
            title = "Lớp 6: Giới từ chỉ vị trí, Trạng từ tần suất & Thì tương lai đơn",
            summary = "Mô tả nhà cửa, trường học, thói quen và dự đoán tương lai với will / might.",
            keyPoints = listOf(
                "Giới từ chỉ vị trí: in (trong), on (trên), under (dưới), between (ở giữa), next to (bên cạnh).",
                "Trạng từ tần suất đứng trước động từ thường, sau động từ To Be: always, usually, often, sometimes, never.",
                "Thì Tương lai đơn: S + will + V₀ (tomorrow, next week, in the future).",
                "Modal verb 'must / mustn't' (phải / không được phép) và 'should / shouldn't' (nên / không nên).",
                "Câu so sánh nhất với tính từ ngắn: the + adj-est (the tallest, the biggest)."
            ),
            example = "She usually walks to school, and she is never late for class.",
            tip = "Sau will, should, must, might động từ luôn ở dạng nguyên mẫu không 'to'!"
        ),

        // ==================== LỚP 7 ====================
        KnowledgeTopic(
            id = "g7_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 7",
            gradeRange = 7..7,
            title = "Lớp 7: Số hữu tỉ, Tỉ lệ thức & Hai đường thẳng song song",
            summary = "Tính chất dãy tỉ số bằng nhau, đại lượng tỉ lệ thuận – nghịch và góc so le trong, đồng vị.",
            keyPoints = listOf(
                "Tỉ lệ thức a/b = c/d ⇔ a·d = b·c.",
                "Dãy tỉ số bằng nhau: a/b = c/d = (a + c)/(b + d) = (a - c)/(b - d).",
                "Đại lượng tỉ lệ thuận: y = k·x (y/x = k); Tỉ lệ nghịch: x·y = a.",
                "Hai đường thẳng song song tạo với cát tuyến các cặp góc so le trong bằng nhau, đồng vị bằng nhau.",
                "Đường trung trực của đoạn thẳng vuông góc với đoạn thẳng tại trung điểm của nó."
            ),
            example = "Tìm x, y biết x/2 = y/3 và x + y = 20 ⇒ x/2 = y/3 = (x+y)/(2+3) = 20/5 = 4 ⇒ x = 8, y = 12.",
            tip = "Khi gặp bài toán chia phần theo tỉ lệ, đặt ngay dãy tỉ số bằng nhau rồi áp dụng cộng tử – cộng mẫu!"
        ),

        // ==================== LỚP 8 ====================
        KnowledgeTopic(
            id = "g8_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 8",
            gradeRange = 8..8,
            title = "Lớp 8: Phân tích đa thức, Định lý Thalès & Tứ giác",
            summary = "Nhân tử chung, hằng đẳng thức bậc 3, định lý Thalès và dấu hiệu nhận biết hình bình hành – thoi – chữ nhật.",
            keyPoints = listOf(
                "(A + B)³ = A³ + 3A²B + 3AB² + B³; A³ - B³ = (A - B)(A² + AB + B²).",
                "Định lý Thalès: Đường thẳng song song với một cạnh tam giác chia hai cạnh kia theo tỉ lệ tương ứng.",
                "Đường trung bình của tam giác song song với cạnh thứ ba và bằng nửa cạnh ấy.",
                "Hình bình hành có 2 đường chéo bằng nhau là Hình chữ nhật; vuông góc với nhau là Hình thoi.",
                "Hai tam giác đồng dạng: ΔA'B'C' ∽ ΔABC (c.c.c, c.g.c, g.g)."
            ),
            example = "Phân tích x² - 9y² = x² - (3y)² = (x - 3y)(x + 3y).",
            tip = "Khi phân tích đa thức thành nhân tử, luôn ưu tiên đặt nhân tử chung trước, sau đó mới dùng hằng đẳng thức!"
        ),

        // ==================== LỚP 9 ====================
        KnowledgeTopic(
            id = "g9_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 9",
            gradeRange = 9..9,
            title = "Lớp 9: Căn bậc hai, Hệ phương trình & Góc với đường tròn",
            summary = "Điều kiện xác định căn thức, giải hệ 2 ẩn, hệ thức lượng tam giác vuông và tứ giác nội tiếp.",
            keyPoints = listOf(
                "√A có nghĩa khi A ≥ 0; √(A²) = |A|.",
                "Đồ thị hàm số y = ax² (a ≠ 0) là Parabol đi qua gốc O, đối xứng qua trục Oy.",
                "Hệ thức lượng tam giác vuông (đường cao h): b² = a·b', h² = b'·c', 1/h² = 1/b² + 1/c².",
                "Góc nội tiếp có số đo bằng nửa số đo cung bị chắn; góc nội tiếp chắn nửa đường tròn bằng 90°.",
                "Tứ giác nội tiếp đường tròn có tổng hai góc đối bằng 180°."
            ),
            example = "Rút gọn √((3 - √10)²) = |3 - √10| = √10 - 3 (vì √10 > 3).",
            tip = "Để chứng minh tứ giác nội tiếp, cách nhanh nhất là chỉ ra tổng hai góc đối bằng 180° hoặc 2 đỉnh kề cùng nhìn 1 cạnh dưới góc bằng nhau!"
        ),

        // ==================== LỚP 10 ====================
        KnowledgeTopic(
            id = "g10_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 10",
            gradeRange = 10..10,
            title = "Lớp 10: Mệnh đề – Tập hợp, Vectơ & Bất phương trình bậc hai",
            summary = "Các phép toán tập hợp (giao, hợp, hiệu), quy tắc cộng vectơ, tích vô hướng và xét dấu tam thức bậc hai.",
            keyPoints = listOf(
                "Phép toán tập hợp: A ∩ B (phần tử thuộc cả hai), A ∪ B (thuộc ít nhất một tập), A \\ B (thuộc A không thuộc B).",
                "Quy tắc ba điểm vectơ: AB⃗ + BC⃗ = AC⃗; Quy tắc hiệu: AB⃗ = OB⃗ - OA⃗.",
                "Tích vô hướng: a⃗·b⃗ = |a⃗|·|b⃗|·cos(a⃗, b⃗) = x₁x₂ + y₁y₂. Hai vectơ vuông góc ⇔ a⃗·b⃗ = 0.",
                "Tam thức f(x) = ax² + bx + c: nếu Δ < 0 thì f(x) luôn cùng dấu với a với mọi x ∈ ℝ.",
                "Tổ hợp & Xác suất: Pₙ = n!, Aₙᵏ = n!/(n-k)!, Cₙᵏ = n!/[k!(n-k)!]."
            ),
            example = "Cho a⃗ = (2; -1) và b⃗ = (3; 6): a⃗·b⃗ = 2·3 + (-1)·6 = 0 ⇒ a⃗ ⊥ b⃗.",
            tip = "Câu thần chú xét dấu tam thức bậc hai khi Δ > 0: 'Trong trái, ngoài cùng' (trong khoảng 2 nghiệm trái dấu với a)!"
        ),

        // ==================== LỚP 11 ====================
        KnowledgeTopic(
            id = "g11_math",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 11",
            gradeRange = 11..11,
            title = "Lớp 11: Phương trình lượng giác, Giới hạn & Vuông góc không gian",
            summary = "Giải phương trình lượng giác cơ bản, giới hạn dãy số – hàm số, quy tắc tính đạo hàm sơ cấp và hình không gian.",
            keyPoints = listOf(
                "sin x = sin α ⇔ x = α + k2π hoặc x = π - α + k2π.",
                "cos x = cos α ⇔ x = ±α + k2π; tan x = tan α ⇔ x = α + kπ.",
                "Giới hạn đặc biệt: lim (sin x / x) khi x→0 = 1; lim (1/nᵏ) khi n→+∞ = 0 (k > 0).",
                "Đường thẳng d ⊥ mp(P) nếu d vuông góc với 2 đường thẳng cắt nhau nằm trong (P).",
                "Định lý ba đường vuông góc: dùng để xác định góc giữa đường thẳng và mặt phẳng."
            ),
            example = "Giải sin x = 1/2 = sin(π/6) ⇒ x = π/6 + k2π hoặc x = 5π/6 + k2π (k ∈ ℤ).",
            tip = "Mọi phương trình lượng giác khi tìm được nghiệm nhớ kiểm tra điều kiện xác định của tan/cot (nếu có)!"
        ),

        // ==================== LỚP 12 ====================
        KnowledgeTopic(
            id = "g12_math_oxyz",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 12",
            gradeRange = 12..12,
            title = "Lớp 12: Hình học không gian Oxyz & Số phức / Thống kê",
            summary = "Phương trình mặt cầu, mặt phẳng, đường thẳng trong không gian Oxyz và công thức tính khoảng cách.",
            keyPoints = listOf(
                "Tọa độ trung điểm M của AB: x_M = (x_A + x_B)/2; Trọng tâm G của ΔABC: x_G = (x_A + x_B + x_C)/3.",
                "Phương trình mặt phẳng qua M₀(x₀,y₀,z₀) có VTPT n⃗ = (A; B; C): A(x-x₀) + B(y-y₀) + C(z-z₀) = 0.",
                "Khoảng cách từ điểm M(x₀,y₀,z₀) đến mp(P): d = |Ax₀ + By₀ + Cz₀ + D| / √(A² + B² + C²).",
                "Phương trình mặt cầu tâm I(a; b; c) bán kính R: (x - a)² + (y - b)² + (z - c)² = R².",
                "Tích có hướng [u⃗, v⃗] dùng để tìm VTPT của mặt phẳng chứa 2 đường cắt nhau hoặc tính diện tích, thể tích."
            ),
            example = "Mặt cầu tâm I(1; -2; 3), R = 4 có phương trình: (x - 1)² + (y + 2)² + (z - 3)² = 16.",
            tip = "Nhìn phương trình mặt phẳng Ax + By + Cz + D = 0, đọc ngay vectơ pháp tuyến n⃗ = (A; B; C)!"
        ),
    )

    val flashcards: List<CurriculumFlashcard> = listOf(
        CurriculumFlashcard("fc_g1_math", Subject.MATH, SchoolLevel.CAP_1, 1, "Số 58 gồm mấy chục và mấy đơn vị?", "5 chục và 8 đơn vị (58 = 50 + 8).", "Chữ số hàng chục đứng bên trái"),
        CurriculumFlashcard("fc_g2_math", Subject.MATH, SchoolLevel.CAP_1, 2, "1 ngày có bao nhiêu giờ và 1 mét bằng bao nhiêu cm?", "1 ngày = 24 giờ\n1 m = 10 dm = 100 cm", "Đơn vị thời gian và độ dài"),
        CurriculumFlashcard("fc_g3_math", Subject.MATH, SchoolLevel.CAP_1, 3, "Công thức chu vi & diện tích hình vuông cạnh a?", "Chu vi: P = a × 4\nDiện tích: S = a × a", "Hình vuông có 4 cạnh bằng nhau"),
        CurriculumFlashcard("fc_g4_math", Subject.MATH, SchoolLevel.CAP_1, 4, "Công thức tìm 2 số biết Tổng và Hiệu?", "Số lớn = (Tổng + Hiệu) : 2\nSố bé = (Tổng - Hiệu) : 2", "Toán Tổng - Hiệu lớp 4"),
        CurriculumFlashcard("fc_g6_math", Subject.MATH, SchoolLevel.CAP_2, 6, "Cách tìm ƯCLN và BCNN qua thừa số nguyên tố?", "ƯCLN: thừa số CHUNG, mũ NHỎ nhất.\nBCNN: thừa số CHUNG & RIÊNG, mũ LỚN nhất.", "Ước chung lớn nhất vs Bội chung nhỏ nhất"),
        CurriculumFlashcard("fc_g7_math", Subject.MATH, SchoolLevel.CAP_2, 7, "Tính chất dãy tỉ số bằng nhau?", "a/b = c/d = (a + c)/(b + d) = (a - c)/(b - d)", "Cộng/trừ tương ứng tử và mẫu"),
        CurriculumFlashcard("fc_g10_math", Subject.MATH, SchoolLevel.CAP_3, 10, "Điều kiện hai vectơ a⃗(x₁, y₁) và b⃗(x₂, y₂) vuông góc?", "Tích vô hướng bằng 0:\na⃗ · b⃗ = x₁x₂ + y₁y₂ = 0", "cos 90° = 0"),
        CurriculumFlashcard("fc_g11_math", Subject.MATH, SchoolLevel.CAP_3, 11, "Công thức nghiệm phương trình cos x = cos α?", "x = α + k2π hoặc x = -α + k2π (k ∈ ℤ)", "Hai góc đối nhau có cos bằng nhau"),
        CurriculumFlashcard("fc_g12_math_oxyz", Subject.MATH, SchoolLevel.CAP_3, 12, "Khoảng cách từ điểm M(x₀, y₀, z₀) đến mặt phẳng Ax+By+Cz+D=0?", "d(M, (P)) = |Ax₀ + By₀ + Cz₀ + D| / √(A² + B² + C²)", "Thay tọa độ điểm chia độ dài VTPT"),
    )

    val exercises: List<ExerciseQuestion> = listOf(
        // Lớp 1
        ExerciseQuestion("ex_g1_m1", Subject.MATH, SchoolLevel.CAP_1, 1, "Số liền sau của số 59 là số nào?", listOf("58", "60", "61", "50"), 1, "Số liền sau của một số thì lớn hơn số đó 1 đơn vị: 59 + 1 = 60."),
        ExerciseQuestion("ex_g1_l1", Subject.LITERATURE, SchoolLevel.CAP_1, 1, "Trong các từ sau, từ nào viết ĐÚNG chính tả?", listOf("con kiền", "cái gế", "con nghé", "bản kẽ"), 2, "Trước nguyên âm 'e' phải dùng 'ngh' (con nghé), còn 'cái ghế' phải dùng 'gh'."),
        // Lớp 2
        ExerciseQuestion("ex_g2_m1", Subject.MATH, SchoolLevel.CAP_1, 2, "Kết quả của phép tính 38 + 27 là:", listOf("55", "65", "64", "75"), 1, "8 + 7 = 15 viết 5 nhớ 1; 3 + 2 + 1 = 6 ⇒ 65."),
        ExerciseQuestion("ex_g2_m2", Subject.MATH, SchoolLevel.CAP_1, 2, "Mỗi hộp có 5 cái bánh. Hỏi 4 hộp như thế có tất cả bao nhiêu cái bánh?", listOf("9 cái", "15 cái", "20 cái", "25 cái"), 2, "Tổng số bánh là 5 × 4 = 20 cái bánh."),
        // Lớp 3
        ExerciseQuestion("ex_g3_m1", Subject.MATH, SchoolLevel.CAP_1, 3, "Một hình vuông có cạnh dài 7 cm. Chu vi của hình vuông đó là:", listOf("14 cm", "28 cm", "49 cm", "21 cm"), 1, "Chu vi hình vuông = cạnh × 4 = 7 × 4 = 28 cm."),
        ExerciseQuestion("ex_g3_m2", Subject.MATH, SchoolLevel.CAP_1, 3, "Số La Mã 'IX' biểu diễn số tự nhiên nào?", listOf("11", "4", "9", "6"), 2, "I đứng trước X nghĩa là 10 - 1 = 9."),
        // Lớp 4
        ExerciseQuestion("ex_g4_m1", Subject.MATH, SchoolLevel.CAP_1, 4, "Tổng của hai số là 40, hiệu của chúng là 8. Số lớn là:", listOf("16", "24", "32", "20"), 1, "Số lớn = (Tổng + Hiệu) : 2 = (40 + 8) : 2 = 24."),
        ExerciseQuestion("ex_g4_m2", Subject.MATH, SchoolLevel.CAP_1, 4, "Phân số nào dưới đây bằng phân số 2/3?", listOf("4/9", "6/9", "4/5", "8/15"), 1, "Nhân cả tử và mẫu của 2/3 với 3 ta được 6/9."),
        // Lớp 5
        ExerciseQuestion("ex_g5_m1", Subject.MATH, SchoolLevel.CAP_1, 5, "Một xe máy đi quãng đường 90 km trong 2 giờ. Vận tốc của xe máy là:", listOf("40 km/h", "45 km/h", "180 km/h", "50 km/h"), 1, "Vận tốc v = s : t = 90 : 2 = 45 km/h."),
        // Lớp 6
        ExerciseQuestion("ex_g6_m1", Subject.MATH, SchoolLevel.CAP_2, 6, "Ước chung lớn nhất (ƯCLN) của 12 và 18 là:", listOf("3", "6", "36", "2"), 1, "12 = 2²·3 và 18 = 2·3² ⇒ ƯCLN(12, 18) = 2·3 = 6."),
        ExerciseQuestion("ex_g6_e1", Subject.ENGLISH, SchoolLevel.CAP_2, 6, "Chọn từ đúng: 'I ___ go to school on Sundays because the school is closed.'", listOf("always", "usually", "never", "often"), 2, "Trường đóng cửa vào Chủ nhật nên dùng 'never' (không bao giờ)."),
        // Lớp 7
        ExerciseQuestion("ex_g7_m1", Subject.MATH, SchoolLevel.CAP_2, 7, "Biết x/3 = y/5 và x + y = 24. Giá trị của x và y lần lượt là:", listOf("x = 9, y = 15", "x = 6, y = 18", "x = 10, y = 14", "x = 8, y = 16"), 0, "Áp dụng dãy tỉ số bằng nhau: x/3 = y/5 = (x+y)/(3+5) = 24/8 = 3 ⇒ x = 9, y = 15."),
        // Lớp 8
        ExerciseQuestion("ex_g8_m1", Subject.MATH, SchoolLevel.CAP_2, 8, "Phân tích đa thức x² - 16 thành nhân tử ta được:", listOf("(x - 4)²", "(x - 4)(x + 4)", "(x - 8)(x + 8)", "(x + 4)²"), 1, "Áp dụng hằng đẳng thức hiệu hai bình phương A² - B² = (A - B)(A + B) với B = 4."),
        // Lớp 9
        ExerciseQuestion("ex_g9_m1", Subject.MATH, SchoolLevel.CAP_2, 9, "Điều kiện xác định của biểu thức √(x - 3) là:", listOf("x > 3", "x ≥ 3", "x ≤ 3", "x ≠ 3"), 1, "Biểu thức √A xác định khi A ≥ 0 ⇔ x - 3 ≥ 0 ⇔ x ≥ 3."),
        // Lớp 10
        ExerciseQuestion("ex_g10_m1", Subject.MATH, SchoolLevel.CAP_3, 10, "Trong mặt phẳng Oxy, cho a⃗ = (2; -4) và b⃗ = (6; m). Để a⃗ ⊥ b⃗ thì giá trị của m là:", listOf("3", "-3", "12", "-12"), 0, "Hai vectơ vuông góc khi a⃗·b⃗ = 0 ⇔ 2·6 + (-4)·m = 0 ⇔ 12 - 4m = 0 ⇔ m = 3."),
        // Lớp 11
        ExerciseQuestion("ex_g11_m1", Subject.MATH, SchoolLevel.CAP_3, 11, "Số nghiệm của phương trình sin x = 1 trên đoạn [0; 2π] là:", listOf("1", "2", "3", "0"), 0, "Trên [0; 2π], sin x = 1 tại duy nhất điểm x = π/2."),
        // Lớp 12
        ExerciseQuestion("ex_g12_m1", Subject.MATH, SchoolLevel.CAP_3, 12, "Trong không gian Oxyz, mặt phẳng (P): 2x - y + 3z - 5 = 0 có một vectơ pháp tuyến là:", listOf("(2; 1; 3)", "(2; -1; 3)", "(2; -1; -5)", "(-1; 3; -5)"), 1, "Hệ số của x, y, z chính là tọa độ vectơ pháp tuyến n⃗ = (2; -1; 3)."),
    )
}
