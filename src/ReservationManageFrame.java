import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReservationManageFrame extends JPanel {

    private String memberId;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color gray = new Color(100, 116, 139);


    public ReservationManageFrame(String memberId) {

        this.memberId = memberId;

        setLayout(new BorderLayout(0, 20));
        setBackground(background);

        // 상단 제목 영역
        JPanel header = new JPanel(
                new GridLayout(2, 1, 0, 6));

        header.setOpaque(false);

        JLabel titleLabel = new JLabel("예약 관리");

        titleLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 30));

        titleLabel.setForeground(navy);

        JLabel subLabel = new JLabel(
                "나의 차량 예약 내역을 확인하고 취소할 수 있습니다.");

        subLabel.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        subLabel.setForeground(gray);

        header.add(titleLabel);
        header.add(subLabel);

        add(header, BorderLayout.NORTH);

        // 회원 정보 카드
        JPanel infoCard = new JPanel(new BorderLayout());
        infoCard.setBackground(Color.WHITE);
        infoCard.setBorder(createCardBorder());

        JPanel memberPanel = new JPanel(
                new GridLayout(2, 1, 0, 5));

        memberPanel.setOpaque(false);

        JLabel memberTitle = new JLabel("예약 회원");

        memberTitle.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        memberTitle.setForeground(gray);

        JLabel memberLabel = new JLabel(memberId);

        memberLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 22));

        memberLabel.setForeground(navy);

        memberPanel.add(memberTitle);
        memberPanel.add(memberLabel);

        JButton refreshButton =
                createButton("새로고침", false);

        JPanel refreshPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 8));

        refreshPanel.setOpaque(false);
        refreshPanel.add(refreshButton);

        infoCard.add(memberPanel, BorderLayout.WEST);
        infoCard.add(refreshPanel, BorderLayout.EAST);

        // 예약 목록 카드
        JPanel resultCard = new JPanel(
                new BorderLayout(0, 15));

        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(createCardBorder());

        JPanel resultHeader = new JPanel(
                new BorderLayout());

        resultHeader.setOpaque(false);

        JLabel resultTitle = new JLabel("나의 예약 내역");

        resultTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        resultTitle.setForeground(navy);

        resultLabel = new JLabel("총 0건의 예약 내역");

        resultLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        resultLabel.setForeground(gray);

        resultHeader.add(resultTitle, BorderLayout.WEST);
        resultHeader.add(resultLabel, BorderLayout.EAST);

        resultCard.add(resultHeader, BorderLayout.NORTH);

        // 예약 내역 테이블
        String[] columns = {
                "예약 번호",
                "차량 ID",
                "차량 번호",
                "차종",
                "예약 신청일",
                "시작 일시",
                "종료 일시",
                "예상 요금",
                "예약 상태"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 7) {
                    return java.math.BigDecimal.class;
                }

                return String.class;
            }
        };

        table = new JTable(tableModel);

        table.setRowHeight(40);

        table.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.setAutoCreateRowSorter(true);

        table.setBackground(Color.WHITE);
        table.setForeground(navy);

        table.setSelectionBackground(
                new Color(224, 231, 255));

        table.setSelectionForeground(navy);

        table.setGridColor(
                new Color(226, 232, 240));

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);

        // 테이블 헤더 디자인
        table.getTableHeader().setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        table.getTableHeader().setBackground(
                new Color(241, 245, 249));

        table.getTableHeader().setForeground(navy);
        table.getTableHeader().setReorderingAllowed(false);

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 42));

        // 테이블 컬럼 너비 설정
        int[] widths = {
                100, 65, 90, 70, 150,
                150, 150, 100, 100
        };

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        // 날짜 및 일반 데이터 가운데 정렬
        javax.swing.table.DefaultTableCellRenderer centerRenderer =
                new javax.swing.table.DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER);

        for (int i = 0; i < 7; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        // 예상 요금 표시 형식
        table.getColumnModel().getColumn(7)
                .setCellRenderer(
                        new javax.swing.table.DefaultTableCellRenderer() {

                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable table, Object value,
                                    boolean isSelected, boolean hasFocus,
                                    int row, int column) {

                                super.getTableCellRendererComponent(
                                        table, value, isSelected,
                                        hasFocus, row, column);

                                setHorizontalAlignment(SwingConstants.CENTER);

                                if (value instanceof Number) {

                                    java.text.DecimalFormat format =
                                            new java.text.DecimalFormat("#,##0.##");

                                    setText(format.format(value) + "원");
                                }

                                return this;
                            }
                        });

        // 예약 상태별 글자 색상 설정
        table.getColumnModel().getColumn(8)
                .setCellRenderer(
                        new javax.swing.table.DefaultTableCellRenderer() {

                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable table, Object value,
                                    boolean isSelected, boolean hasFocus,
                                    int row, int column) {

                                super.getTableCellRendererComponent(
                                        table, value, isSelected,
                                        hasFocus, row, column);

                                setHorizontalAlignment(SwingConstants.CENTER);

                                setFont(new Font(
                                        "맑은 고딕", Font.BOLD, 13));

                                String status = String.valueOf(value);

                                switch (status) {

                                    case "예약 완료":
                                        setForeground(blue);
                                        break;

                                    case "이용 완료":
                                        setForeground(new Color(22, 128, 80));
                                        break;

                                    case "예약 취소":
                                        setForeground(new Color(220, 38, 38));
                                        break;

                                    default:
                                        setForeground(navy);
                                }

                                return this;
                            }
                        });

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)));

        scrollPane.getViewport().setBackground(Color.WHITE);

        resultCard.add(scrollPane, BorderLayout.CENTER);

        // 하단 예약 취소 영역
        JPanel bottom = new JPanel(new BorderLayout());

        bottom.setOpaque(false);

        JLabel guide = new JLabel(
                "이용 시작 전이며 대여하지 않은 예약만 취소할 수 있습니다.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        guide.setForeground(gray);

        JButton cancelButton =
                createButton("선택 예약 취소", true);

        cancelButton.setPreferredSize(
                new Dimension(170, 42));

        bottom.add(guide, BorderLayout.WEST);
        bottom.add(cancelButton, BorderLayout.EAST);

        resultCard.add(bottom, BorderLayout.SOUTH);

        // 중앙 화면 구성
        JPanel center = new JPanel(
                new BorderLayout(0, 20));

        center.setOpaque(false);

        center.add(infoCard, BorderLayout.NORTH);
        center.add(resultCard, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // 기존 기능 이벤트 연결
        refreshButton.addActionListener(
                e -> loadReservations());

        cancelButton.addActionListener(
                e -> cancelReservation());

        // 화면 실행 시 예약 내역 조회
        loadReservations();
    }

    // 카드 테두리 디자인
    private javax.swing.border.Border createCardBorder() {

        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(
                        20, 22, 20, 22));
    }

    // 공통 버튼 디자인
    private JButton createButton(String text, boolean primary) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        button.setBackground(primary
                ? blue : new Color(226, 232, 240));

        button.setForeground(primary
                ? Color.WHITE : navy);

        button.setPreferredSize(new Dimension(120, 40));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // 로그인한 회원의 예약 내역 조회
    private void loadReservations() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT R.RESERVATION_ID,
                       R.VEHICLE_ID,
                       V.VEHICLE_NUMBER,
                       V.VEHICLE_TYPE,
                       TO_CHAR(R.RESERVATION_DATE,
                               'YYYY-MM-DD HH24:MI') AS RES_DATE,
                       TO_CHAR(R.START_TIME,
                               'YYYY-MM-DD HH24:MI') AS START_DATE,
                       TO_CHAR(R.END_TIME,
                               'YYYY-MM-DD HH24:MI') AS END_DATE,
                       R.EXPECTED_FEE,
                       R.RESERVATION_STATUS
                FROM RESERVATIONS R
                JOIN VEHICLES V
                  ON R.VEHICLE_ID = V.VEHICLE_ID
                WHERE R.MEMBER_ID = ?
                ORDER BY R.RESERVATION_DATE DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, memberId);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                            rs.getString("RESERVATION_ID"),
                            rs.getString("VEHICLE_ID"),
                            rs.getString("VEHICLE_NUMBER"),
                            rs.getString("VEHICLE_TYPE"),
                            rs.getString("RES_DATE"),
                            rs.getString("START_DATE"),
                            rs.getString("END_DATE"),
                            rs.getBigDecimal("EXPECTED_FEE"),
                            convertStatus(
                                    rs.getString("RESERVATION_STATUS"))
                    });
                }
            }

            resultLabel.setText(
                    "총 " + tableModel.getRowCount() + "건의 예약 내역");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "예약 내역 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 예약 상태를 한글로 변환
    private String convertStatus(String status) {

        return switch (status) {
            case "RESERVED" -> "예약 완료";
            case "COMPLETED" -> "이용 완료";
            case "CANCELLED" -> "예약 취소";
            default -> status;
        };
    }

    // 선택한 예약 취소
    private void cancelReservation() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this, "취소할 예약을 선택해주세요.");

            return;
        }

        int modelRow =
                table.convertRowIndexToModel(selectedRow);

        String reservationId =
                tableModel.getValueAt(modelRow, 0).toString();

        String status =
                tableModel.getValueAt(modelRow, 8).toString();

        // 예약 완료 상태인 경우에만 취소 가능
        if (!"예약 완료".equals(status)) {

            JOptionPane.showMessageDialog(
                    this, "취소할 수 없는 예약입니다.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "예약 번호: " + reservationId
                        + "\n해당 예약을 취소하시겠습니까?",
                "예약 취소 확인",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // 예약 상태 변경
        String sql = """
                UPDATE RESERVATIONS R
                SET RESERVATION_STATUS = 'CANCELLED'
                WHERE R.RESERVATION_ID = ?
                  AND R.MEMBER_ID = ?
                  AND R.RESERVATION_STATUS = 'RESERVED'
                  AND R.START_TIME > SYSDATE
                  AND NOT EXISTS (
                      SELECT 1
                      FROM RENTALS T
                      WHERE T.RESERVATION_ID = R.RESERVATION_ID
                  )
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement pstmt =
                         conn.prepareStatement(sql)) {

                pstmt.setString(1, reservationId);
                pstmt.setString(2, memberId);

                int result = pstmt.executeUpdate();

                if (result == 1) {

                    conn.commit();

                    JOptionPane.showMessageDialog(
                            this, "예약이 취소되었습니다.");

                } else {

                    conn.rollback();

                    JOptionPane.showMessageDialog(
                            this,
                            "이미 이용이 시작되었거나 취소할 수 없는 예약입니다.");
                }

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

            loadReservations();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "예약 취소 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }
}