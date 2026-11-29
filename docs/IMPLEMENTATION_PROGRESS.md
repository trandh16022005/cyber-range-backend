# Tiến độ triển khai Cyber Range

## Đối chiếu seed với database chính

- Phục hồi snapshot mới của schema public từ cyber_range_db vào config_audit_20261129191622 trên PostgreSQL kiểm thử. Hai seed SSH và Web chạy thành công. Số Scenario, nhiệm vụ, tiêu chí, Range, Asset và Service lần lượt là 5, 18, 33, 3, 2 và 2 trước và sau seed. Không cần ghi thêm cấu hình lên database chính.
- Exercise Web #4 đã có Assessment #4, hai học viên RED và hai học viên BLUE. Lần kiểm tra cho thấy chưa có WHITE, Lab STOPPED và chưa có lượt được duyệt. Giảng viên chọn học viên WHITE trong Participants rồi khởi động Lab và duyệt lượt qua Lab Workflow.
- Danh mục Practice Labs có bảy nhóm và chưa có bài. Hai seed trong database/seeds thuộc luồng Exercise và không cung cấp bài cho danh mục độc lập.

## Web Lab — đọc danh mục, điều tra và phiếu quan sát

- Đã bổ sung yêu cầu GET danh mục qua Runner và đối chiếu phản hồi HTTP cùng Event OBSERVED của Collector. Khi có migration 006, RED cần hoàn thành bước này trước khi kích hoạt tình huống mô phỏng. Image Web hiện dùng tag v2.
- BLUE mở chi tiết Event từ bảng nhật ký, chọn chứng cứ và rà soát các điều kiện trước khi nộp. WHITE có workspace riêng, xem mốc đã xảy ra và lưu hoặc nộp phiếu cá nhân. Giảng viên xem phiếu đã nộp. Phiếu đã nộp được khóa và thao tác nộp lặp trả lại phiếu hiện hành.
- Migration 006 đã chạy trên PostgreSQL kiểm thử và bản phục hồi web_student_restore_20261129190921. Sau khi người dùng xác nhận, đã áp dụng vào cyber_range_db và kiểm tra có hai bảng web_red_reads, web_observation_notes. Nếu cần rollback ứng dụng, giữ nguyên hai bảng để bảo toàn dữ liệu.
- Đã kiểm tra Docker cô lập. GET danh mục trả HTTP 200 và Collector đọc được bản ghi OBSERVED ACCESS tương ứng. Nghiệm thu ba vai trò bằng tài khoản thật trên giao diện chính còn chờ.
- Maven test đạt 18/18 trên PostgreSQL cô lập và production build đạt. Đã nạp bản mới trên sản phẩm chính, My Labs trả HTTP 200 và Runner nhận danh sách Web job thành công. Exercise Web #4 hiện có 0 lượt được duyệt và 0 học viên WHITE. Phân công WHITE và duyệt lượt trong Lab Workflow là các điều kiện còn thiếu để nghiệm thu bằng tài khoản thật.

## My Labs cho học viên RED và BLUE

- `/my-labs` dùng chung thẻ bài Web và SSH, có bộ lọc Tất cả, Web, SSH. Liên kết workspace giữ bộ lọc khi quay về. Workspace SSH mở qua `/my-labs/ssh/:id` và chỉ tìm trong danh sách lượt được API trả cho học viên.
- SSH trả thêm tên Exercise và tên đội trong phản hồi bài thực hành để thẻ và workspace dùng dữ liệu thật. Giao diện dùng ID làm phương án hiển thị khi kết nối tới Backend bản cũ.
- RED có trạng thái kiểm tra kết nối và bước tiếp theo. Web hiển thị hạn hai phút và thời điểm kích hoạt. BLUE có điều hướng theo phần việc, danh sách điều kiện còn thiếu và trạng thái lưu nháp. Giảng viên tiếp tục dùng màn hình điều phối hiện tại.
- Kiểm chứng: Maven test 18/18 trên PostgreSQL cô lập, gồm kiểm tra tên Exercise và đội trên phản hồi SSH. TypeScript và Vite build đạt. Kiểm tra HTTP tại `/my-labs` và route SSH mới trả 200, API SSH chưa đăng nhập trả 401 qua proxy.
- Chưa nghiệm thu qua trình duyệt bằng tài khoản thật cho bốn luồng Web RED, Web BLUE, SSH RED và SSH BLUE. Chưa xác minh thao tác bàn phím và màn hình hẹp trong phiên xác thực.

## Web Attack V1 — 29/11
- COMPLETED: sửa binding UUID nullable trong WebObservationService. Maven compile đạt trên Java 21.
- PostgreSQL kiểm thử cổng 55840 đã áp dụng 004, seed Web hai lượt và 005 (ghi nhận yêu cầu/kết quả probe RED).
- IN_PROGRESS: nối Runner, API và giao diện. READY không kích hoạt generator. RED cần phê duyệt và probe HTTP thành công.
- 004, 005 và seed V1 đã áp dụng trên cyber_range_db sau khi người dùng xác nhận. Đã phục hồi dump pre-web-v1-20261129-063139.dump vào web_restore_20261129063139 trên cổng 55840, chạy migration trên bản phục hồi và chạy seed hai lần. DB chính trả tổng điểm 0 + 15 + 0 + 10.
- DTO/API WebPracticeController, WebPracticeService, WebSubmissionService và WebPracticePage đã nối các bước từ duyệt đến công bố. Docker test bốn container healthy. Build frontend đạt và 14 test cũ đạt với PostgreSQL. Đang kiểm thử nghiệp vụ Web và phân quyền.
- COMPLETED (kiểm tra ngày 29/11 lúc 12:56): Maven compile/test với cyber_range_test tại cổng 55840 đạt 18/18, gồm SSH và bốn ca Web. TypeScript và production build đạt. Compose Web kiểm thử có bốn container healthy, mạng internal và probe từ generator đến Web Server thành công.
- WebPractice DTO, WebSubmissionService và WebPracticePage hiển thị Evidence của đúng phiên bản nộp, ID báo cáo, trạng thái xác minh và các Event học viên đã chọn. WebPracticeIntegrationTest kiểm tra projection này và gọi qua Spring Security với RED, BLUE, người ngoài lượt và request chưa xác thực. Chấm thử đúng/một phần/sai cho 25/25, 20/25, 10/25 khi điểm báo cáo thủ công là 10.
- COMPLETED (12:58): sau lỗi quyền Start-Service lúc đầu, Windows báo PostgreSQL Running và 5432 accepting connections. Truy vấn chỉ đọc xác nhận database chính có training_lab_sessions, practice_submissions và connection_checked_at; Scenario PUBLISHED, 4 task/25 điểm, Web Training Range ACTIVE. Chưa có Exercise Web ở thời điểm đối chiếu. Không chạy lại migration.
- Đã chạy ứng dụng chính bằng Maven Spring Boot. 8080 lắng nghe, /login trên 5173 trả HTTP 200, API Web chưa đăng nhập trả 401 cả trực tiếp lẫn qua proxy. Log Runner ghi nhận xác thực thành công. Docker Desktop đang chạy. Phiên Docker và PostgreSQL kiểm thử riêng đã dừng sau kiểm tra, giữ lại volume/dữ liệu.
- Đã xác minh Exercise #4 RUNNING, Scenario #6, Assessment #4 của Blue Team Alpha và Web Lab READY trên database chính. RED và BLUE đều có học viên được phân công đúng đội.
- BLOCKED tại bước INSTRUCTOR/ADMIN duyệt lượt trên giao diện. Tại lần đối chiếu, phiên Lab có heartbeat mới và chưa có bản ghi Web Practice. Đã mở Lab Workflow của Exercise #4 trong trình duyệt.
- Hồi quy My Labs trên PostgreSQL cô lập xác nhận RED và BLUE nhận danh sách rỗng trước phê duyệt và nhận cùng ID lượt với vai trò tương ứng sau phê duyệt. Tài khoản ngoài Exercise vẫn nhận danh sách rỗng. Maven đạt 18/18 test, gồm hồi quy SSH.
- My Labs đã có mã nguồn hiển thị Exercise Web được giao trước phê duyệt. API mới GET /api/v1/web-practice/assignments trả thông tin Exercise, Scenario, vai trò, đội, Lab và điều kiện còn thiếu. Lab Workflow hiển thị tiến độ duyệt cho Assessment đang chọn.
- Maven đạt 18/18 trên PostgreSQL cô lập, gồm kiểm tra bài Web trước/sau duyệt, đội RED khác, heartbeat hết hạn và phiên đã dừng. Backend chính cần restart để nạp API mới. Tại thời điểm kiểm tra, Lab Web và Lab SSH đều đang chạy.
- NOT_VERIFIED trên sản phẩm chính: hiển thị thẻ mới bằng tài khoản thật, lượt của hai đội sau phê duyệt, thực hành và công bố điểm sau refresh.
- Đã chuyển quyết định hiển thị My Labs từ WebPracticeRepository sang WebPracticeService. Repository trả dữ liệu theo phạm vi phân công. My Labs và Web Lab dùng chung điều kiện READY dựa trên heartbeat và health check.
- DTO được nhóm theo WebPractice, WebLabRuntime và WebSubmission. Tên trường JSON giữ nguyên. Điểm tự động tiếp tục do AutomatedScoringService và ScoringEngine tính.
- Hồi quy 13:32 đạt 18/18 test trên PostgreSQL cô lập, gồm phê duyệt qua HTTP với INSTRUCTOR, từ chối STUDENT, sai phiên hoặc sai đội, chặn công bố sớm và giữ điểm MANUAL khi chấm lại. Frontend production build đạt.
- Kiểm tra chỉ đọc trên database chính vẫn thấy Exercise #4 và một Lab SSH đang chạy. Exercise #4 có 0 lượt Web Practice. Chờ thời điểm có thể khởi động lại Backend và nghiệm thu trình duyệt với tài khoản thật.

## Nộp bài có phiên bản và xác nhận trước công bố

- TIME_THRESHOLD dùng durationField (giây), maximumSeconds và score. Engine phân biệt chưa đo, giá trị không hợp lệ, vượt ngưỡng và đạt. Đã thêm kiểm thử biên 0 và 60 giây.
- SSH Practice lưu snapshot bài nộp trong lịch sử cùng người nộp, Assessment, Team, Lab Session và phiên bản. Yêu cầu bổ sung mở lại phần báo cáo. CONFIRM_REVIEW xác nhận phiên bản, PUBLISH_REVIEW mới ghi điểm chính thức. REVIEW tiếp tục hỗ trợ bài nộp cũ chưa có submittedBy.
- Database chính đang dùng rubric cũ. Còn cần cấu hình rubric riêng, chấm tự động khi nộp, điểm thủ công theo criterion và nghiệm thu trình duyệt trên dữ liệu chính. Chưa chạy migration.

## Scoring dùng chung

- Tách xử lý rule và phép chuẩn hóa vào package scoring. Assessment tiếp tục điều phối giao dịch và bảo vệ kết quả REVIEWED trước lần chấm lại.
- Thêm SET_MATCH theo tỷ lệ ID đúng trên hợp hai tập và hỗ trợ điểm một phần khi Criterion có cấu hình tương ứng. Cấu hình SSH đang dùng rule cũ. Chưa áp dụng migration hoặc đổi điểm trên database chính.
- Còn lại tích hợp tiêu chí SSH với SET_MATCH, TIME_THRESHOLD, phiên bản bài nộp, giao diện review và nghiệm thu qua trình duyệt.

## Checkbox điều tra và DTO bài thực hành

- Lượt ACTIVE của Exercise #3 đã xác nhận cảnh báo, nhưng chưa lưu lựa chọn bản ghi. Qua mã nguồn, bảng chỉ nhận callback chọn khi BLUE đã xác nhận cảnh báo. Chưa xác minh điều kiện cụ thể làm nút bị khóa trong phiên trình duyệt gặp lỗi.
- Tách cột chọn, tô sáng dòng đã chọn, hiển thị số lượng và liệt kê các điều kiện còn thiếu. Giữ bản nháp theo ID lượt qua polling và khôi phục lựa chọn đã lưu khi mở lại.
- Defensive Tasks lấy từ Assessment Results, trả thêm taskId và giữ name/maximum. Dữ liệu chính của Assessment #3 có bảy tên nhiệm vụ và tổng 100 điểm. Chưa thu được payload của lỗi chỉ hiện số thứ tự.
- Đã tách request và response SSH Practice sang package dto. Nghiệm thu đăng nhập BLUE, lưu điều tra và kiểm tra luồng ba vai trò trên giao diện chính vẫn còn.

## Event và Alert trong bài thực hành SSH

- Trước thay đổi, Exercise #3 có lượt APPROVED, kết nối NONE, một Event xác thực thành công và không có Alert. Mô phỏng trước đây chỉ lưu trạng thái trong lượt.
- Bộ dữ liệu cố định nay đi qua ingress và Detection Engine, ghi nguồn SSH_PRACTICE và provenance SIMULATED_PRACTICE. Correlation tách nguồn Collector. Workflow vận hành thực từ chối thao tác phản ứng lên Alert mô phỏng. Evidence mới lưu ID Alert, còn rubric dùng các Event thực sự được Engine liên kết.
- Viewer hiển thị bộ lọc, trang, ID Alert và nguồn dữ liệu trên 100 Event gần nhất. Raw log từ Collector hiện không được trả cho học viên. Phân trang server và lọc/redact raw log Collector còn lại.
- Hồi quy trên PostgreSQL cô lập xác nhận STUDENT BLUE tải lượt đã có Event, mô phỏng phát lại vẫn chỉ có sáu Event và một Alert, và điểm phục hồi đúng/sai là 100/85 theo rubric. TypeScript và Vite build đạt. Chưa thu được stack trace của request STUDENT trả 500 trên sản phẩm chính và chưa nghiệm thu đủ ba vai trò qua giao diện.

## Kiểm tra khởi động sản phẩm chính

- Đã lưu cấu hình PostgreSQL trong thư mục riêng của tài khoản Windows và chạy `./mvnw.cmd spring-boot:run` với `cyber_range_db`. Backend khởi động trên `127.0.0.1:8080` với Hibernate validate, Runner xác thực và gửi heartbeat `RUNNING` được Backend chấp nhận. Frontend trả HTTP 200 trên cổng 5173 và proxy tới API có bảo vệ trả HTTP 401 khi thiếu xác thực.
- Lỗi duyệt lượt trong giao diện vẫn cần tái hiện với phiên đăng nhập ADMIN hoặc INSTRUCTOR. Chưa áp dụng migration hoặc thay đổi Exercise Lifecycle trong bước cấu hình này.

## Exercise Lifecycle và duyệt lượt SSH

- Trang chi tiết Exercise có nút vòng đời cho ADMIN và INSTRUCTOR. Frontend đọc thao tác từ Backend, theo dõi yêu cầu dừng Lab và cập nhật Exercise sau khi Runner xác nhận. Lab Workflow giữ khả năng chọn Exercise đang chạy, tạm dừng và đã kết thúc để xem lại.
- API kiểm tra điều kiện duyệt cho đội RED và phiên hiện tại trước khi bật nút. Giao dịch duyệt kiểm tra lại điều kiện và từ chối nếu mã phiên đã thay đổi. API thao tác của học viên kiểm tra trạng thái Exercise trong giao dịch ghi.
- Maven đạt 8/8 trên PostgreSQL cô lập. TypeScript và Vite build đạt. Sau khi PostgreSQL chính hoạt động trở lại, truy vấn chỉ đọc xác nhận SQLState `42P01` vì thiếu `public.ssh_practice_runs`, đồng thời xác nhận thiếu bảng lịch sử và index của migration 003.
- Đã phục hồi bản sao lưu mới `cyber_range_db-before-practice-20261128114307.dump` trên cụm riêng và chạy lặp thành công migration 002/003. Số Exercise, Assessment, Event và Evidence giữ nguyên. Nghiệm thu trình duyệt chính và migration chính đang chờ xác nhận.

## Khởi động sản phẩm Windows từ Spring Boot

- Backend chính kiểm tra cấu hình, sinh Service Token trong bộ nhớ và đưa Runner cùng Vite vào Windows Job Object. Hibernate xác minh `cyber_range_db/public`. Khi nhận tín hiệu dừng mềm, Backend yêu cầu Runner dừng phiên qua workflow hiện có trước khi đóng các tiến trình con.
- Tệp mới gồm bốn lớp trong package `runtime` và `WindowsProcessJobTest`. Tệp sửa gồm `pom.xml`, điểm vào `CyberRangeBackendApplication`, `SshLabService`, `runner.py`, README và hướng dẫn SSH. Các bài tích hợp và fixture cho phép thêm cổng kiểm thử cục bộ `55440` với cùng tên database cô lập.
- Đã chạy bằng Maven và cấu hình Run của IntelliJ. IntelliJ cần Node trên `PATH`. Main Backend và Vite lắng nghe loopback. Exercise 3 chuyển từ chờ dừng sang `STOPPED` qua Runner, Frontend trả HTTP 200 và API qua proxy từ chối yêu cầu thiếu credential với HTTP 403. Đã kiểm tra thiếu mật khẩu, cổng bị chiếm, khóa chống Runner trùng, `Ctrl+C` và buộc dừng JVM. Runner và Vite thoát trong các lần dừng kiểm thử.
- Maven compile đạt. Hồi quy đạt 8/8 trên PostgreSQL cô lập ở `127.0.0.1:55440/cyber_range_test`. `npm run build` gồm TypeScript và build Vite đạt. Cú pháp Python và Compose đạt.
- **Còn kiểm chứng trên môi trường chính.** Mở một phiên mới qua tài khoản có quyền để quan sát `READY`, rồi dừng mềm Backend khi phiên đang chạy. Chưa áp dụng migration vào database chính trong lần thay đổi này. Chưa nghiệm thu luồng sinh viên trên môi trường chính.

**INCOMPLETE** — Đã xác minh thu thập sự kiện thực trên môi trường chính. Nghiệm thu Alert, phản ứng và chấm điểm trên môi trường chính còn thiếu Alert hợp lệ.

## Đã hoàn thành

- Migration và seed SSH đã áp dụng vào cyber_range_db qua các lượt đã được phê duyệt. Hibernate validate đã đạt trên kết nối chỉ đọc. Exercise 3 dùng Assessment 3 của Blue Team Alpha và bảy Criteria tổng 100 điểm.
- Backend chạy trên 127.0.0.1:8080. Vite trả HTTP 200 cho trang đăng nhập trên 5173. Lab 342bf283-0ff2-4b19-b445-353ddb7ae5a4 có ba container healthy và heartbeat RUNNING.
- Một lượt xác thực hợp lệ trên Lab chính tạo đúng một dòng Accepted publickey trong auth.log. Collector đã gửi hết hàng đợi và PostgreSQL lưu Event 2, SSH_AUTH_SUCCESS, nguồn OPENSSH_COLLECTOR, tài khoản lab-user và có khóa Collector. Exercise 3 có 0 Alert tại thời điểm kiểm tra.
- Maven test thành công với 3 unit test đạt và 2 test PostgreSQL bỏ qua vì chưa có cụm 55439. TypeScript, Vite build, Compose config và Git diff --check đều đạt. Kết quả End-to-End cô lập trước đó được lưu tại [hồ sơ nghiệm thu](ssh-defensive-progress.md).

## Quyết định và tệp thay đổi

Lượt này thêm docs/IMPLEMENTATION_PROGRESS.md. Giữ nguyên mã nguồn, dữ liệu seed và schema hiện hành. Giữ Lab chính chạy để người dùng kiểm tra Event qua giao diện. Dữ liệu kiểm thử vẫn thuộc môi trường cô lập. Danh mục tệp của các lượt trước nằm trong [hồ sơ nghiệm thu](ssh-defensive-progress.md).

## Tiếp tục sau gián đoạn

1. Đăng nhập ADMIN hoặc INSTRUCTOR, mở Lab Workflow của Exercise 3 và chọn Tải sự kiện gần nhất. Đối chiếu Event 2 với bản ghi PostgreSQL và nghiệm thu các màn hình có bảo vệ.
2. Khi có Alert hợp lệ từ hoạt động thực tế, kiểm tra tiếp nhận, phản ứng, Incident Report, Evidence, thời gian và điểm. Dùng [runbook](ssh-defensive-workflow.md) để tái hiện integration test trên PostgreSQL cô lập nếu cần.
3. Dừng Lab từ giao diện sau demo và kiểm tra STOPPED. Chỉ cập nhật COMPLETED sau khi đủ bằng chứng nghiệm thu môi trường chính.


## Nâng cấp luồng thực hành cho sinh viên

INCOMPLETE. Baseline test-compile đạt. Bản hiện có đã có màn hình ba vai trò và migration 002. Đang hoàn thiện xác nhận sự cố, báo cáo có cấu trúc, Evidence và công bố điểm vào Assessment. Migration nghiệp vụ tiếp tục chờ sao lưu, phục hồi thử và phê duyệt.


### Checkpoint bàn giao SSH có hướng dẫn

- **INCOMPLETE trên môi trường chính.** `cyber_range_db` đã qua Hibernate validate qua kết nối chỉ đọc và chưa có bảng `ssh_practice_runs`. Cần phê duyệt migration 002 và 003, sau đó bật `SSH_PRACTICE_ENABLED=true` ở Backend và runner, phân công RED/BLUE và nghiệm thu bằng ba tài khoản thật. Nếu cấu hình chính thay đổi sau bản backup, sao lưu lại ngay trước khi áp dụng.
- **Đã hoàn thiện mã.** Bổ sung xác nhận phát hiện, chọn bằng chứng, đo thời gian học viên, đề xuất và duyệt phản ứng mô phỏng, báo cáo 10 mục có bản nháp lưu server và công bố bài nộp vào Assessment. Evidence mang provenance `TRAINING_SIMULATION`. Thao tác SSH được cấp quyền của RED tạo Event quan sát thật. WHITE chỉ quan sát trong Exercise được giao.
- **Docker và cấu hình.** Compose dùng hai image local chia sẻ giữa các phiên. Runner build khi thiếu image và khởi động bằng image sẵn có. CORS mặc định cho phép hai địa chỉ Vite loopback trên cổng 5173. Docker Lab giữ mạng nội bộ và không cần terminal cho học viên.
- **Kiểm thử.** Maven 7 đạt, không lỗi và không skip. Hai lượt chấm phục hồi đúng/sai cho 100/85. TypeScript, Vite build, Compose config và Git diff --check đạt. Browser Edge headless với ba tài khoản thực sự đăng nhập qua UI trên database cô lập đã hoàn thành Lab. Đối chiếu PostgreSQL có một Event SSH_AUTH_SUCCESS từ OPENSSH_COLLECTOR, bảy Evidence TRAINING_SIMULATION, báo cáo phiên bản 1, Assessment REVIEWED 100 điểm và Lab STOPPED. BLUE xem lại được điểm sau khi dừng.
- **Backup.** Đã kiểm tra archive `target/database-backups/cyber_range_db-before-practice-20261128062444.dump`, phục hồi thử vào `cyber_range_restore_20261128062444` trên cổng 55439 và chạy thành công cả 002 lẫn 003. Chưa áp dụng các script này lên database chính.
- **Tệp mới.** `database/migrations/003_ssh_practice_assessment.sql`, `assessment/service/SshPracticeAssessmentPublisher.java`.
- **Tệp sửa.** Compose, runner, `application.properties`, `SshPracticePage.tsx`, `ScoreEvidence.tsx`, `AssessmentScoreEvidenceResponse.java`, `Assessment.java`, `AssessmentResult.java`, `SshAssessmentEvaluator.java`, `SshPracticeRepository.java`, `SshLabService.java`, `SshPracticeService.java`, `SshPracticeIntegrationTest.java`, tài liệu kiến trúc, runbook SSH và tệp tiến độ này. Không xóa tệp, commit hoặc push.
