package com.example.data

import com.example.model.CurriculumFlashcard
import com.example.model.ExerciseQuestion
import com.example.model.KnowledgeTopic
import com.example.model.SchoolLevel
import com.example.model.Subject

object StemCurriculumData {

    val topics: List<KnowledgeTopic> = listOf(
        // ==================== TOÁN ====================
        KnowledgeTopic(
            id = "math_c1_1",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 1–3",
            gradeRange = 1..3,
            title = "Bốn phép tính cơ bản & Bảng cửu chương",
            summary = "Nền tảng cộng, trừ, nhân, chia trong phạm vi 100.000 và thứ tự thực hiện phép tính.",
            keyPoints = listOf(
                "Tính trong ngoặc () trước, ngoài ngoặc sau.",
                "Nhân chia trước, cộng trừ sau theo thứ tự từ trái sang phải.",
                "Tính chất giao hoán: a + b = b + a; a × b = b × a.",
                "Tính chất kết hợp: (a + b) + c = a + (b + c).",
                "Số nào nhân với 0 cũng bằng 0; không chia cho 0."
            ),
            example = "Tính: 12 + 4 × 5 = 12 + 20 = 32. Nếu có ngoặc: (12 + 4) × 5 = 16 × 5 = 80.",
            tip = "Khi nhân nhẩm với 11 (số có 2 chữ số), cộng 2 chữ số rồi đặt vào giữa!"
        ),
        KnowledgeTopic(
            id = "math_c1_2",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 4–5",
            gradeRange = 4..5,
            title = "Phân số, Số thập phân & Chu vi – Diện tích",
            summary = "Quy đồng, rút gọn phân số, tỉ số phần trăm và công thức hình học phẳng cơ bản.",
            keyPoints = listOf(
                "Chu vi hình chữ nhật: P = (a + b) × 2; Diện tích: S = a × b.",
                "Diện tích hình tam giác: S = (đáy × chiều cao) : 2.",
                "Diện tích hình thang: S = ((a + b) × h) : 2.",
                "Chu vi hình tròn: C = d × 3,14 = r × 2 × 3,14; Diện tích: S = r × r × 3,14.",
                "Vận tốc = Quãng đường : Thời gian (v = s : t)."
            ),
            example = "Hình thang có 2 đáy 6 cm và 10 cm, cao 4 cm: S = ((6 + 10) × 4) : 2 = 32 cm².",
            tip = "Nhớ đổi cùng đơn vị đo trước khi tính diện tích hoặc vận tốc nhé!"
        ),
        KnowledgeTopic(
            id = "math_c2_1",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 6–7",
            gradeRange = 6..7,
            title = "Số nguyên, Lũy thừa & Tam giác bằng nhau",
            summary = "Quy tắc dấu số nguyên, phép tính lũy thừa và các trường hợp bằng nhau của tam giác.",
            keyPoints = listOf(
                "Nhân hai số cùng dấu cho kết quả dương (+), khác dấu cho kết quả âm (-).",
                "Nhân hai lũy thừa cùng cơ số: aᵐ · aⁿ = aᵐ⁺ⁿ; Chia: aᵐ : aⁿ = aᵐ⁻ⁿ (a ≠ 0).",
                "Tổng 3 góc trong một tam giác luôn bằng 180°.",
                "Ba trường hợp bằng nhau của tam giác: c.c.c, c.g.c, g.c.g.",
                "Định lý Pytago (tam giác vuông): a² + b² = c² (c là cạnh huyền)."
            ),
            example = "Tam giác vuông có hai cạnh góc vuông 3 cm và 4 cm ⇒ cạnh huyền c = √(3² + 4²) = 5 cm.",
            tip = "Bộ ba số Pytago hay gặp: (3, 4, 5), (5, 12, 13), (6, 8, 10)."
        ),
        KnowledgeTopic(
            id = "math_c2_2",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 8–9",
            gradeRange = 8..9,
            title = "7 Hằng đẳng thức & Phương trình bậc hai",
            summary = "Biến đổi đại số nhanh bằng hằng đẳng thức và giải phương trình bậc hai bằng biệt thức Δ.",
            keyPoints = listOf(
                "(A + B)² = A² + 2AB + B²; (A - B)² = A² - 2AB + B².",
                "Hiệu hai bình phương: A² - B² = (A - B)(A + B).",
                "Phương trình ax² + bx + c = 0 (a ≠ 0): Δ = b² - 4ac.",
                "Δ > 0: 2 nghiệm phân biệt; Δ = 0: nghiệm kép x = -b/(2a); Δ < 0: vô nghiệm.",
                "Hệ thức Vi-ét: x₁ + x₂ = -b/a; x₁ · x₂ = c/a."
            ),
            example = "Giải x² - 5x + 6 = 0: Δ = 25 - 24 = 1 > 0 ⇒ x₁ = 3, x₂ = 2 (hoặc nhẩm x₁+x₂=5, x₁x₂=6).",
            tip = "Nếu a + b + c = 0 thì phương trình luôn có một nghiệm x₁ = 1 và nghiệm kia x₂ = c/a."
        ),
        KnowledgeTopic(
            id = "math_c3_1",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 10–11",
            gradeRange = 10..11,
            title = "Hàm số, Lượng giác & Cấp số",
            summary = "Hệ thức lượng trong tam giác, công thức lượng giác và cấp số cộng – cấp số nhân.",
            keyPoints = listOf(
                "Định lý Cosin: a² = b² + c² - 2bc·cos(A); Định lý Sin: a/sinA = b/sinB = c/sinC = 2R.",
                "Hệ thức lượng giác cơ bản: sin²x + cos²x = 1; tanx = sinx/cosx.",
                "Công thức cộng: sin(a + b) = sin(a)cos(b) + cos(a)sin(b).",
                "Cấp số cộng: uₙ = u₁ + (n - 1)d; Tổng Sₙ = n(u₁ + uₙ)/2.",
                "Cấp số nhân: uₙ = u₁ · qⁿ⁻¹."
            ),
            example = "Với sin α = 3/5 và α nhọn: cos α = √(1 - 9/25) = 4/5 ⇒ tan α = 3/4.",
            tip = "Nhớ câu thần chú: 'Sin đi học, Cos không hư, Tang đoàn kết, Cotang kết đoàn'."
        ),
        KnowledgeTopic(
            id = "math_c3_2",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 12",
            gradeRange = 12..12,
            title = "Đạo hàm, Khảo sát hàm số & Nguyên hàm – Tích phân",
            summary = "Công thức đạo hàm, cực trị hàm số, mũ – logarit và tích phân cơ bản.",
            keyPoints = listOf(
                "(xⁿ)' = n·xⁿ⁻¹; (sin x)' = cos x; (cos x)' = -sin x; (eˣ)' = eˣ; (ln x)' = 1/x.",
                "Hàm số đồng biến trên K khi y' ≥ 0 (chỉ bằng 0 tại hữu hạn điểm).",
                "Logarit: logₐ(bc) = logₐb + logₐc; logₐ(bⁿ) = n·logₐb.",
                "Nguyên hàm: ∫xⁿ dx = xⁿ⁺¹/(n + 1) + C (n ≠ -1).",
                "Thể tích khối chóp: V = (1/3) · B · h; Khối cầu: V = (4/3)πR³."
            ),
            example = "Tính ∫₀² 3x² dx = [x³]₀² = 2³ - 0³ = 8.",
            tip = "Kiểm tra lại kết quả nguyên hàm bằng cách lấy đạo hàm kết quả vừa tìm được!"
        ),

        // ==================== VẬT LÝ ====================
        KnowledgeTopic(
            id = "physics_c1_1",
            subject = Subject.PHYSICS,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 4–5 (Khoa học)",
            gradeRange = 1..5,
            title = "Ánh sáng, Âm thanh, Nhiệt & Năng lượng",
            summary = "Khám phá các hiện tượng vật lý gần gũi trong đời sống: truyền nhiệt, âm thanh, bóng tối và điện an toàn.",
            keyPoints = listOf(
                "Âm thanh phát ra khi vật rung động và truyền được qua chất rắn, lỏng, khí (nhanh nhất trong chất rắn).",
                "Ánh sáng truyền theo đường thẳng trong môi trường trong suốt.",
                "Kim loại (đồng, nhôm, sắt) dẫn nhiệt tốt; gỗ, nhựa, không khí dẫn nhiệt kém.",
                "Nước sôi ở 100°C và đông đặc thành đá ở 0°C.",
                "Không chạm tay ướt vào ổ điện; tránh xa dây điện bị hở."
            ),
            example = "Nồi nấu bằng nhôm dẫn nhiệt nhanh để nấu chín thức ăn, còn quai nồi bọc nhựa để không bị bỏng tay.",
            tip = "Bóng của một vật thay đổi kích thước và hướng tùy theo vị trí nguồn sáng!"
        ),
        KnowledgeTopic(
            id = "physics_c2_1",
            subject = Subject.PHYSICS,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 6–7",
            gradeRange = 6..7,
            title = "Khối lượng riêng, Áp suất & Phản xạ ánh sáng",
            summary = "Đo đạc cơ học cơ bản, lực đẩy Ác-si-mét và định luật phản xạ ánh sáng.",
            keyPoints = listOf(
                "Khối lượng riêng: D = m / V (kg/m³); Trọng lượng riêng: d = 10·D.",
                "Áp suất chất rắn: p = F / S (N/m² hay Pa). Giảm diện tích bị ép để tăng áp suất.",
                "Lực đẩy Ác-si-mét: F_A = d · V (V là thể tích phần chất lỏng bị vật chiếm chỗ).",
                "Định luật phản xạ ánh sáng: Góc phản xạ bằng góc tới (i' = i).",
                "Ảnh tạo bởi gương phẳng là ảnh ảo, lớn bằng vật."
            ),
            example = "Vật có thể tích 0,002 m³ chìm hoàn toàn trong nước (d = 10.000 N/m³) chịu F_A = 10.000 × 0,002 = 20 N.",
            tip = "Lưỡi dao càng mỏng (S nhỏ) thì áp suất tạo ra càng lớn, cắt càng bén!"
        ),
        KnowledgeTopic(
            id = "physics_c2_2",
            subject = Subject.PHYSICS,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 8–9",
            gradeRange = 8..9,
            title = "Định luật Ôm, Công suất điện & Quang hình",
            summary = "Mạch điện nối tiếp – song song, công cơ học, nhiệt lượng và thấu kính.",
            keyPoints = listOf(
                "Định luật Ôm: I = U / R (A).",
                "Đoạn mạch nối tiếp: I = I₁ = I₂, U = U₁ + U₂, R_tđ = R₁ + R₂.",
                "Đoạn mạch song song: U = U₁ = U₂, I = I₁ + I₂, 1/R_tđ = 1/R₁ + 1/R₂.",
                "Công suất điện: P = U · I = I² · R (W); Nhiệt lượng Jun-Len-xơ: Q = I² · R · t.",
                "Nhiệt lượng thu vào/tỏa ra: Q = m · c · Δt."
            ),
            example = "Điện trở R = 10 Ω mắc vào hiệu điện thế U = 20 V ⇒ Cường độ dòng điện I = 20/10 = 2 A.",
            tip = "Đổi thời gian sang giây (s) khi tính điện năng A = P · t theo đơn vị Jun (J)."
        ),
        KnowledgeTopic(
            id = "physics_c3_1",
            subject = Subject.PHYSICS,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 10–11",
            gradeRange = 10..11,
            title = "Định luật Niu-tơn, Bảo toàn cơ năng & Điện trường",
            summary = "Chuyển động biến đổi đều, 3 định luật Niu-tơn, động lượng, điện tích và từ trường.",
            keyPoints = listOf(
                "Chuyển động thẳng biến đổi đều: v = v₀ + a·t; s = v₀t + ½at².",
                "Định luật II Niu-tơn: F = m · a (N).",
                "Động lượng: p = m · v; Động năng: W_đ = ½mv²; Thế năng trọng trường: W_t = mgh.",
                "Định luật Cu-lông: F = k · |q₁q₂| / (ε·r²) với k = 9·10⁹ N·m²/C².",
                "Suất điện động cảm ứng: |e_c| = |ΔΦ / Δt|."
            ),
            example = "Vật 2 kg rơi tự do từ độ cao 5 m (g = 10 m/s²): Cơ năng W = mgh = 2 × 10 × 5 = 100 J.",
            tip = "Khi bỏ qua ma sát và lực cản, cơ năng của hệ được bảo toàn hoàn toàn!"
        ),
        KnowledgeTopic(
            id = "physics_c3_2",
            subject = Subject.PHYSICS,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 12",
            gradeRange = 12..12,
            title = "Dao động điều hòa, Sóng cơ & Điện xoay chiều",
            summary = "Con lắc lò xo, con lắc đơn, giao thoa sóng, mạch RLC và lượng tử ánh sáng.",
            keyPoints = listOf(
                "Phương trình dao động điều hòa: x = A·cos(ωt + φ); v_max = ωA; a_max = ω²A.",
                "Con lắc lò xo: ω = √(k/m), T = 2π√(m/k). Con lắc đơn: ω = √(g/l).",
                "Bước sóng: λ = v · T = v / f.",
                "Mạch RLC nối tiếp: Z = √(R² + (Z_L - Z_C)²); Cộng hưởng khi Z_L = Z_C (ω²LC = 1).",
                "Năng lượng phôtôn: ε = h·f = hc / λ."
            ),
            example = "Khi xảy ra cộng hưởng điện (Z_L = Z_C), tổng trở Z = R đạt cực tiểu nên I đạt cực đại.",
            tip = "Nhớ trục vòng tròn lượng giác để tính nhanh thời gian đi giữa các li độ!"
        ),

        // ==================== HÓA HỌC ====================
        KnowledgeTopic(
            id = "chem_c1_1",
            subject = Subject.CHEMISTRY,
            level = SchoolLevel.CAP_1,
            gradeLabel = "Lớp 4–5 (Khoa học)",
            gradeRange = 1..5,
            title = "Ba thể của chất, Hỗn hợp & Biến đổi hóa học",
            summary = "Nhận biết chất rắn – lỏng – khí, sự hòa tan và biến đổi chất trong tự nhiên.",
            keyPoints = listOf(
                "Chất tồn tại ở 3 thể: rắn (giữ hình dạng), lỏng (chảy, theo bình chứa), khí (lan tỏa).",
                "Hỗn hợp gồm hai hay nhiều chất trộn lẫn (vd: nước muối); dung dịch là hỗn hợp đồng nhất.",
                "Sự biến đổi lý học: chỉ đổi hình dạng/trạng thái (nước đá tan chảy).",
                "Sự biến đổi hóa học: tạo ra chất mới (sắt bị gỉ, đốt cháy giấy).",
                "Không khí gồm khoảng 78% Nitơ, 21% Ôxi và 1% các khí khác."
            ),
            example = "Hòa tan muối vào nước thu được dung dịch nước muối (biến đổi lý học); đun đường cháy thành than là biến đổi hóa học.",
            tip = "Để tách muối ra khỏi nước biển, người dân dùng cách làm bay hơi nước (phơi muối)!"
        ),
        KnowledgeTopic(
            id = "chem_c2_1",
            subject = Subject.CHEMISTRY,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 6–8",
            gradeRange = 6..8,
            title = "Nguyên tử, Mol, Bảo toàn khối lượng & Nồng độ",
            summary = "Cấu tạo nguyên tử, định luật bảo toàn khối lượng và công thức tính mol – nồng độ.",
            keyPoints = listOf(
                "Nguyên tử gồm hạt nhân (proton +, nơtron không mang điện) và vỏ electron (-).",
                "Định luật bảo toàn khối lượng: Tổng khối lượng chất tham gia = Tổng khối lượng sản phẩm.",
                "Số mol: n = m / M; Ở đkc (25°C, 1 bar): V = 24,79 · n (lít).",
                "Nồng độ phần trăm: C% = (m_ct / m_dd) × 100%.",
                "Nồng độ mol: C_M = n / V_dd (mol/l hay M)."
            ),
            example = "Tính số mol của 11,2 g Sắt (M_Fe = 56): n = 11,2 / 56 = 0,2 mol.",
            tip = "Luôn cân bằng phương trình hóa học trước khi đặt số mol vào tính toán!"
        ),
        KnowledgeTopic(
            id = "chem_c2_2",
            subject = Subject.CHEMISTRY,
            level = SchoolLevel.CAP_2,
            gradeLabel = "Lớp 9",
            gradeRange = 9..9,
            title = "Oxit, Axit, Bazơ, Muối & Dãy hoạt động kim loại",
            summary = "Tính chất hóa học đặc trưng của hợp chất vô cơ và dãy hoạt động hóa học của kim loại.",
            keyPoints = listOf(
                "Axit làm quỳ tím hóa đỏ; Bazơ tan (kiềm) làm quỳ tím hóa xanh và phenolphtalein hóa hồng.",
                "Phản ứng trung hòa: Axit + Bazơ → Muối + Nước.",
                "Dãy hoạt động: K, Na, Ba, Ca, Mg, Al, Zn, Fe, Ni, Sn, Pb, (H), Cu, Hg, Ag, Pt, Au.",
                "Kim loại đứng trước H đẩy được H₂ ra khỏi dung dịch axit HCl, H₂SO₄ loãng.",
                "Hiđrocacbon tiêu biểu: Metan (CH₄), Etilen (C₂H₄ - làm mất màu Br₂), Axetilen (C₂H₂)."
            ),
            example = "Fe + 2HCl → FeCl₂ + H₂↑; còn Cu đứng sau H nên không phản ứng với HCl loãng.",
            tip = "Câu nhớ dãy kim loại: 'Khi Nào Bạn Cần May Áo Záp Sắt Nhớ Sang Phố Hỏi Cửa Hàng Á Phi Âu'."
        ),
        KnowledgeTopic(
            id = "chem_c3_1",
            subject = Subject.CHEMISTRY,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 10–11",
            gradeRange = 10..11,
            title = "Bảng tuần hoàn, Liên kết hóa học & Cân bằng điện li",
            summary = "Quy luật biến đổi tuần hoàn, phản ứng oxi hóa – khử, pH dung dịch và dẫn xuất hữu cơ.",
            keyPoints = listOf(
                "Liên kết ion: lực hút tĩnh điện giữa ion dương và âm; Liên kết cộng hóa trị: dùng chung electron.",
                "Oxi hóa - khử: 'Khử cho - O nhận' (Chất khử tăng số oxi hóa, chất oxi hóa giảm).",
                "Giá trị pH: pH < 7 môi trường axit, pH = 7 trung tính, pH > 7 môi trường kiềm.",
                "Ancol etylic (C₂H₅OH) tác dụng với Na giải phóng H₂; Axit axetic (CH₃COOH) có tính axit yếu.",
                "Phản ứng este hóa giữa axit cacboxylic và ancol có xúc tác H₂SO₄ đặc, đun nóng."
            ),
            example = "Dung dịch HCl 0,01 M có [H⁺] = 10⁻² M ⇒ pH = -log(10⁻²) = 2 (môi trường axit).",
            tip = "Nhớ quy tắc: Tổng số oxi hóa trong một phân tử trung hòa luôn bằng 0!"
        ),
        KnowledgeTopic(
            id = "chem_c3_2",
            subject = Subject.CHEMISTRY,
            level = SchoolLevel.CAP_3,
            gradeLabel = "Lớp 12",
            gradeRange = 12..12,
            title = "Este – Lipit, Cacbohiđrat, Amin & Đại cương Kim loại",
            summary = "Trọng tâm Hóa hữu cơ 12 và điện phân, ăn mòn kim loại, kim loại kiềm – sắt – nhôm.",
            keyPoints = listOf(
                "Este no, đơn chức, mạch hở có công thức chung CₙH₂ₙO₂ (n ≥ 2). Thủy phân trong kiềm là phản ứng xà phòng hóa.",
                "Glucozơ (C₆H₁₂O₆) và Fructozơ đều tham gia phản ứng tráng bạc với AgNO₃/NH₃.",
                "Amino axit có tính lưỡng tính (chứa cả nhóm -NH₂ bazơ và -COOH axit).",
                "Al và Al₂O₃ là chất lưỡng tính (tan trong cả dung dịch axit mạnh và kiềm mạnh).",
                "Ăn mòn điện hóa xảy ra khi có 2 điện cực khác chất tiếp xúc nhau trong dung dịch điện li."
            ),
            example = "CH₃COOC₂H₅ + NaOH → CH₃COONa + C₂H₅OH (Phản ứng xà phòng hóa etyl axetat).",
            tip = "Saccarozơ không có phản ứng tráng bạc, nhưng khi thủy phân cho Glucozơ và Fructozơ đều tráng bạc!"
        ),
    )

    val flashcards: List<CurriculumFlashcard> = listOf(
        // Toán
        CurriculumFlashcard("math_g2_fc1", Subject.MATH, SchoolLevel.CAP_1, 3, "Thứ tự thực hiện phép tính không có ngoặc?", "Nhân chia trước, cộng trừ sau (từ trái sang phải).", "Ưu tiên phép nhân/chia"),
        CurriculumFlashcard("math_g5_fc1", Subject.MATH, SchoolLevel.CAP_1, 5, "Công thức diện tích hình thang?", "S = ((a + b) × h) : 2\n(Tổng độ dài hai đáy nhân chiều cao rồi chia cho 2)", "Hình thang có 2 đáy a, b"),
        CurriculumFlashcard("math_g5_fc2", Subject.MATH, SchoolLevel.CAP_1, 5, "Công thức chu vi & diện tích hình tròn bán kính r?", "Chu vi: C = 2 × r × 3,14\nDiện tích: S = r × r × 3,14", "Số Pi ≈ 3,14"),
        CurriculumFlashcard("math_g7_fc1", Subject.MATH, SchoolLevel.CAP_2, 7, "Định lý Pytago trong tam giác vuông?", "Bình phương cạnh huyền bằng tổng bình phương hai cạnh góc vuông: c² = a² + b²", "Tam giác vuông"),
        CurriculumFlashcard("math_g8_fc1", Subject.MATH, SchoolLevel.CAP_2, 8, "Hằng đẳng thức: (A + B)² = ? và A² - B² = ?", "(A + B)² = A² + 2AB + B²\nA² - B² = (A - B)(A + B)", "2 hằng đẳng thức hay dùng nhất"),
        CurriculumFlashcard("math_g9_fc1", Subject.MATH, SchoolLevel.CAP_2, 9, "Hệ thức Vi-ét cho ax² + bx + c = 0 (Δ ≥ 0)?", "Tổng: x₁ + x₂ = -b/a\nTích: x₁ · x₂ = c/a", "Tổng trừ b/a, tích c/a"),
        CurriculumFlashcard("math_g10_fc1", Subject.MATH, SchoolLevel.CAP_3, 10, "Định lý Cosin trong tam giác ABC?", "a² = b² + c² - 2bc · cos(A)", "Góc xen giữa b và c"),
        CurriculumFlashcard("math_g12_fc1", Subject.MATH, SchoolLevel.CAP_3, 12, "Đạo hàm của sin(x), cos(x), eˣ và ln(x)?", "(sin x)' = cos x\n(cos x)' = -sin x\n(eˣ)' = eˣ\n(ln x)' = 1/x", "Nhớ dấu trừ ở (cos x)'"),

        // Vật Lý
        CurriculumFlashcard("phys_g4_fc1", Subject.PHYSICS, SchoolLevel.CAP_1, 4, "Âm thanh truyền nhanh nhất trong môi trường nào?", "Chất rắn (rồi đến chất lỏng, chậm nhất trong chất khí; không truyền qua chân không).", "Rắn > Lỏng > Khí"),
        CurriculumFlashcard("phys_g7_fc1", Subject.PHYSICS, SchoolLevel.CAP_2, 7, "Định luật phản xạ ánh sáng?", "Tia phản xạ nằm trong mặt phẳng tới và góc phản xạ bằng góc tới (i' = i).", "Góc tới = góc phản xạ"),
        CurriculumFlashcard("phys_g8_fc1", Subject.PHYSICS, SchoolLevel.CAP_2, 8, "Công thức lực đẩy Ác-si-mét?", "F_A = d · V\n(d: trọng lượng riêng chất lỏng, V: thể tích phần chất lỏng bị chiếm chỗ)", "Đơn vị Niutơn (N)"),
        CurriculumFlashcard("phys_g9_fc1", Subject.PHYSICS, SchoolLevel.CAP_2, 9, "Công thức Định luật Ôm và Công suất điện?", "I = U / R\nP = U · I = I² · R = U² / R", "U (Vôn), I (Ampe), R (Ôm)"),
        CurriculumFlashcard("phys_g10_fc1", Subject.PHYSICS, SchoolLevel.CAP_3, 10, "Định luật II Niu-tơn?", "F = m · a (Gia tốc cùng hướng với hợp lực, tỉ lệ thuận với lực và tỉ lệ nghịch với khối lượng).", "Đơn vị lực: N = kg·m/s²"),
        CurriculumFlashcard("phys_g12_fc1", Subject.PHYSICS, SchoolLevel.CAP_3, 12, "Chu kỳ con lắc lò xo và con lắc đơn?", "Con lắc lò xo: T = 2π√(m/k)\nCon lắc đơn: T = 2π√(l/g)", "Đều có hệ số 2π"),

        // Hóa Học
        CurriculumFlashcard("chem_g5_fc1", Subject.CHEMISTRY, SchoolLevel.CAP_1, 5, "Thành phần chính của không khí?", "Khoảng 78% khí Nitơ, 21% khí Ôxi và 1% hơi nước, CO₂ cùng các khí khác.", "78% và 21%"),
        CurriculumFlashcard("chem_g8_fc1", Subject.CHEMISTRY, SchoolLevel.CAP_2, 8, "Công thức tính số mol theo khối lượng và thể tích đkc?", "n = m / M\nV (ở 25°C, 1 bar) = 24,79 × n (lít)", "M là khối lượng mol (g/mol)"),
        CurriculumFlashcard("chem_g9_fc1", Subject.CHEMISTRY, SchoolLevel.CAP_2, 9, "Cách nhận biết dung dịch Axit và Bazơ bằng quỳ tím?", "Axit làm quỳ tím hóa ĐỎ.\nBazơ tan (kiềm) làm quỳ tím hóa XANH.", "Axit - Đỏ, Bazơ - Xanh"),
        CurriculumFlashcard("chem_g10_fc1", Subject.CHEMISTRY, SchoolLevel.CAP_3, 10, "Quy tắc phản ứng oxi hóa - khử?", "Chất khử: nhường electron (số oxi hóa tăng).\nChất oxi hóa: nhận electron (số oxi hóa giảm).", "Khử cho - O nhận"),
        CurriculumFlashcard("chem_g12_fc1", Subject.CHEMISTRY, SchoolLevel.CAP_3, 12, "Công thức chung của este no, đơn chức, mạch hở?", "CₙH₂ₙO₂ (n ≥ 2). Ví dụ: HCOOCH₃ (n = 2).", "Tạo bởi axit no và ancol no đơn chức"),
    )

    val exercises: List<ExerciseQuestion> = listOf(
        // Toán
        ExerciseQuestion("q_math_1", Subject.MATH, SchoolLevel.CAP_1, 3, "Giá trị của biểu thức 24 + 16 : 4 là bao nhiêu?", listOf("10", "28", "20", "32"), 1, "Thực hiện phép chia trước: 16 : 4 = 4, sau đó 24 + 4 = 28."),
        ExerciseQuestion("q_math_2", Subject.MATH, SchoolLevel.CAP_1, 5, "Một hình chữ nhật có chiều dài 12 cm, chiều rộng 8 cm. Chu vi của hình chữ nhật đó là:", listOf("20 cm", "40 cm", "96 cm", "36 cm"), 1, "Chu vi P = (12 + 8) × 2 = 20 × 2 = 40 cm."),
        ExerciseQuestion("q_math_3", Subject.MATH, SchoolLevel.CAP_2, 7, "Tam giác vuông có hai cạnh góc vuông lần lượt dài 6 cm và 8 cm. Độ dài cạnh huyền là:", listOf("10 cm", "14 cm", "12 cm", "48 cm"), 0, "Theo định lý Pytago: c = √(6² + 8²) = √(36 + 64) = √100 = 10 cm."),
        ExerciseQuestion("q_math_4", Subject.MATH, SchoolLevel.CAP_2, 9, "Phương trình x² - 7x + 10 = 0 có hai nghiệm là:", listOf("x = 2 và x = 5", "x = -2 và x = -5", "x = 1 và x = 10", "Vô nghiệm"), 0, "Theo Vi-ét: x₁ + x₂ = 7 và x₁·x₂ = 10, suy ra hai nghiệm là 2 và 5."),
        ExerciseQuestion("q_math_5", Subject.MATH, SchoolLevel.CAP_3, 11, "Với mọi góc x, biểu thức sin²x + cos²x luôn có giá trị bằng:", listOf("0", "2", "1", "-1"), 2, "Đây là hằng đẳng thức lượng giác cơ bản nhất: sin²x + cos²x = 1."),
        ExerciseQuestion("q_math_6", Subject.MATH, SchoolLevel.CAP_3, 12, "Đạo hàm của hàm số y = x³ - 3x + 2 là:", listOf("3x² - 3", "x² - 3", "3x² + 2", "3x - 3"), 0, "Áp dụng (xⁿ)' = n·xⁿ⁻¹: (x³)' = 3x², (-3x)' = -3, (2)' = 0 ⇒ y' = 3x² - 3."),

        // Vật Lý
        ExerciseQuestion("q_phys_1", Subject.PHYSICS, SchoolLevel.CAP_1, 4, "Vật liệu nào sau đây dẫn nhiệt TỐT nhất?", listOf("Gỗ khô", "Nhựa", "Nhôm", "Len"), 2, "Nhôm là kim loại nên dẫn nhiệt tốt, còn gỗ, nhựa, len dẫn nhiệt kém."),
        ExerciseQuestion("q_phys_2", Subject.PHYSICS, SchoolLevel.CAP_2, 8, "Một khối sắt có thể tích 0,001 m³ nhúng chìm hoàn toàn trong nước (d = 10.000 N/m³). Lực đẩy Ác-si-mét tác dụng lên khối sắt là:", listOf("1 N", "10 N", "100 N", "0,1 N"), 1, "F_A = d · V = 10.000 × 0,001 = 10 N."),
        ExerciseQuestion("q_phys_3", Subject.PHYSICS, SchoolLevel.CAP_2, 9, "Đặt hiệu điện thế U = 12 V vào hai đầu điện trở R = 4 Ω. Cường độ dòng điện chạy qua điện trở là:", listOf("48 A", "3 A", "0,33 A", "8 A"), 1, "Theo định luật Ôm: I = U / R = 12 / 4 = 3 A."),
        ExerciseQuestion("q_phys_4", Subject.PHYSICS, SchoolLevel.CAP_3, 10, "Một vật khối lượng 2 kg chuyển động với gia tốc 3 m/s². Hợp lực tác dụng lên vật có độ lớn:", listOf("1,5 N", "5 N", "6 N", "0,67 N"), 2, "Theo định luật II Niu-tơn: F = m · a = 2 × 3 = 6 N."),
        ExerciseQuestion("q_phys_5", Subject.PHYSICS, SchoolLevel.CAP_3, 12, "Trong mạch điện xoay chiều RLC nối tiếp, hiện tượng cộng hưởng điện xảy ra khi:", listOf("Z_L > Z_C", "Z_L < Z_C", "Z_L = Z_C", "R = 0"), 2, "Cộng hưởng xảy ra khi cảm kháng bằng dung kháng (Z_L = Z_C), khi đó Z_min = R."),

        // Hóa Học
        ExerciseQuestion("q_chem_1", Subject.CHEMISTRY, SchoolLevel.CAP_1, 5, "Khí nào chiếm tỉ lệ lớn nhất (khoảng 78%) trong không khí?", listOf("Khí Ôxi", "Khí Nitơ", "Khí Cacbonic", "Hơi nước"), 1, "Không khí gồm khoảng 78% Nitơ, 21% Ôxi và 1% các khí khác."),
        ExerciseQuestion("q_chem_2", Subject.CHEMISTRY, SchoolLevel.CAP_2, 8, "Số mol của 32 gam Đồng (Cu, M = 64 g/mol) là:", listOf("0,5 mol", "2 mol", "1 mol", "0,25 mol"), 0, "Áp dụng công thức n = m / M = 32 / 64 = 0,5 mol."),
        ExerciseQuestion("q_chem_3", Subject.CHEMISTRY, SchoolLevel.CAP_2, 9, "Kim loại nào sau đây KHÔNG tác dụng với dung dịch axit HCl loãng?", listOf("Magie (Mg)", "Kẽm (Zn)", "Sắt (Fe)", "Đồng (Cu)"), 3, "Đồng (Cu) đứng sau Hiđro (H) trong dãy hoạt động hóa học nên không đẩy được H₂ khỏi HCl."),
        ExerciseQuestion("q_chem_4", Subject.CHEMISTRY, SchoolLevel.CAP_3, 11, "Dung dịch có độ pH = 3 mang môi trường gì?", listOf("Môi trường trung tính", "Môi trường bazơ", "Môi trường axit", "Lưỡng tính"), 2, "pH < 7 là môi trường axit, pH = 7 trung tính, pH > 7 là môi trường kiềm (bazơ)."),
        ExerciseQuestion("q_chem_5", Subject.CHEMISTRY, SchoolLevel.CAP_3, 12, "Chất nào sau đây có tính lưỡng tính (tan trong cả dung dịch axit và kiềm)?", listOf("NaCl", "Al₂O₃", "CuO", "Fe₂O₃"), 1, "Nhôm (Al) và Nhôm oxit (Al₂O₃), Al(OH)₃ có tính lưỡng tính."),
    )
}
