import javax.swing.*;
import java.awt.Component;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class ReservationService {

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    // 차량 예약 처리
    public static boolean reserveVehicle(
            Component parent,
            String memberId,
            String vehicleId,
            String startTime,
            String endTime) {

        try {

            LocalDateTime start =
                    LocalDateTime.parse(startTime, formatter);

            LocalDateTime end =
                    LocalDateTime.parse(endTime, formatter);

            // 예약 시간 검사
            if (!end.isAfter(start)) {
                JOptionPane.showMessageDialog(
                        parent,
                        "종료 시간은 시작 시간보다 늦어야 합니다.");
                return false;
            }

            if (!start.isAfter(LocalDateTime.now())) {
                JOptionPane.showMessageDialog(
                        parent,
                        "예약 시작시간은 현재 이후여야 합니다.");
                return false;
            }

            // 예약 정보 확인
            int confirm = JOptionPane.showConfirmDialog(
                    parent,
                    "회원 ID: " + memberId
                            + "\n차량 ID: " + vehicleId
                            + "\n시작 일시: " + startTime
                            + "\n종료 일시: " + endTime
                            + "\n\n해당 차량을 예약하시겠습니까?",
                    "차량 예약 확인",
                    JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return false;
            }

            // 예약 저장 프로시저 호출
            String sql =
                    "{call SP_RESERVE_VEHICLE(?,?,?,?,?,?)}";

            try (Connection conn =
                         DBConnection.getConnection()) {

                // 자동 커밋 해제
                conn.setAutoCommit(false);

                try (CallableStatement cstmt =
                             conn.prepareCall(sql)) {

                    // IN 매개변수 설정
                    cstmt.setString(1, memberId);
                    cstmt.setString(2, vehicleId);

                    cstmt.setTimestamp(
                            3, Timestamp.valueOf(start));

                    cstmt.setTimestamp(
                            4, Timestamp.valueOf(end));

                    // OUT 매개변수 등록
                    cstmt.registerOutParameter(
                            5, Types.VARCHAR);

                    cstmt.registerOutParameter(
                            6, Types.VARCHAR);

                    // 프로시저 실행
                    cstmt.execute();

                    // 예약 결과 확인
                    String reservationId = cstmt.getString(5);
                    String resultMessage = cstmt.getString(6);

                    if (reservationId != null
                            && "예약 성공".equals(resultMessage)) {

                        // 예약 성공 시 데이터 저장
                        conn.commit();

                        JOptionPane.showMessageDialog(
                                parent,
                                "예약이 완료되었습니다."
                                        + "\n예약 번호: "
                                        + reservationId);

                        return true;

                    } else {

                        // 예약 실패 시 작업 취소
                        conn.rollback();

                        JOptionPane.showMessageDialog(
                                parent,
                                "예약 실패: " + resultMessage);

                        return false;
                    }

                } catch (SQLException e) {

                    conn.rollback();
                    throw e;
                }
            }

        } catch (java.time.format.DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    parent, "날짜 형식: yyyy-MM-dd HH:mm");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    parent, "예약 처리 중 오류가 발생했습니다.");

            e.printStackTrace();
        }

        return false;
    }
}