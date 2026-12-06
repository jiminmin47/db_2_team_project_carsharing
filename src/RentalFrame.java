import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class RentalFrame extends JPanel {

    private String memberId;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color gray = new Color(100, 116, 139);
    private final Color green = new Color(22, 128, 80);


    public RentalFrame(String memberId) {

        this.memberId = memberId;

        setLayout(new BorderLayout(0, 20));
        setBackground(background);

        // 상단 제목 영역
        JPanel header = new JPanel(
                new GridLayout(2, 1, 0, 6));

        header.setOpaque(false);

        JLabel titleLabel = new JLabel("대여 및 반납");

        titleLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 30));

        titleLabel.setForeground(navy);

        JLabel subLabel = new JLabel(
                "예약한 차량을 대여하고 반납할 수 있습니다.");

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

        JLabel memberTitle = new JLabel("이용 회원");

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
                createButton("새로고침",
                        new Color(226, 232, 240), navy);

        JPanel refreshPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 8));

        refreshPanel.setOpaque(false);
        refreshPanel.add(refreshButton);

        infoCard.add(memberPanel, BorderLayout.WEST);
        infoCard.add(refreshPanel, BorderLayout.EAST);

        // 차량 이용 내역 카드
        JPanel resultCard = new JPanel(
                new BorderLayout(0, 15));

        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(createCardBorder());

        JPanel resultHeader = new JPanel(
                new BorderLayout());

        resultHeader.setOpaque(false);

        JLabel resultTitle = new JLabel("차량 이용 내역");

        resultTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        resultTitle.setForeground(navy);

        resultLabel = new JLabel("총 0건의 이용 내역");

        resultLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        resultLabel.setForeground(gray);

        resultHeader.add(resultTitle, BorderLayout.WEST);
        resultHeader.add(resultLabel, BorderLayout.EAST);

        resultCard.add(resultHeader, BorderLayout.NORTH);

        // 대여 내역 테이블
        String[] columns = {
                "예약 번호",
                "차량 ID",
                "차량 번호",
                "예약 시작",
                "예약 종료",
                "대여 번호",
                "실제 대여 시간",
                "실제 반납 시간",
                "주행 거리",
                "이용 상태"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 8) {
                    return BigDecimal.class;
                }

                return String.class;
            }
        };

        table = new JTable(tableModel);

        table.setRowHeight(40);

        table.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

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

        // 컬럼 너비 설정
        int[] widths = {
                95, 60, 85, 140, 140,
                95, 140, 140, 85, 95
        };

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        // 일반 데이터 가운데 정렬 및 빈 값 표시
        javax.swing.table.DefaultTableCellRenderer centerRenderer =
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

                        if (value == null) {
                            setText("-");
                            setForeground(gray);
                        } else {
                            setForeground(navy);
                        }

                        return this;
                    }
                };

        for (int i = 0; i < 8; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        // 주행 거리 표시 형식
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

                                if (value instanceof Number) {

                                    java.text.DecimalFormat format =
                                            new java.text.DecimalFormat("#,##0.##");

                                    setText(format.format(value) + " km");
                                    setForeground(navy);

                                } else {

                                    setText("-");
                                    setForeground(gray);
                                }

                                return this;
                            }
                        });

        // 이용 상태별 글자 색상 설정
        table.getColumnModel().getColumn(9)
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

                                    case "대여 전":
                                        setForeground(gray);
                                        break;

                                    case "대여 중":
                                        setForeground(blue);
                                        break;

                                    case "반납 완료":
                                        setForeground(green);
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

        // 하단 대여 및 반납 버튼 영역
        JPanel bottom = new JPanel(new BorderLayout());

        bottom.setOpaque(false);

        JLabel guide = new JLabel(
                "예약 시간에 차량을 대여할 수 있으며, 반납 후 결제를 진행해주세요.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        guide.setForeground(gray);

        JButton rentalButton =
                createButton("차량 대여", blue, Color.WHITE);

        JButton returnButton =
                createButton("차량 반납", green, Color.WHITE);

        rentalButton.setPreferredSize(
                new Dimension(130, 42));

        returnButton.setPreferredSize(
                new Dimension(130, 42));

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttonPanel.setOpaque(false);

        buttonPanel.add(rentalButton);
        buttonPanel.add(returnButton);

        bottom.add(guide, BorderLayout.WEST);
        bottom.add(buttonPanel, BorderLayout.EAST);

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
                e -> loadRentals());

        rentalButton.addActionListener(
                e -> startRental());

        returnButton.addActionListener(
                e -> returnVehicle());

        // 화면 실행 시 이용 내역 조회
        loadRentals();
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
    private JButton createButton(String text,
                                 Color bgColor,
                                 Color fgColor) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        button.setBackground(bgColor);
        button.setForeground(fgColor);

        button.setPreferredSize(
                new Dimension(120, 40));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }


    // 예약 및 대여 내역 조회
    private void loadRentals() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT R.RESERVATION_ID,
                       R.VEHICLE_ID,
                       V.VEHICLE_NUMBER,
                       TO_CHAR(R.START_TIME,
                           'YYYY-MM-DD HH24:MI') AS START_DATE,
                       TO_CHAR(R.END_TIME,
                           'YYYY-MM-DD HH24:MI') AS END_DATE,
                       T.RENTAL_ID,
                       TO_CHAR(T.RENTAL_START,
                           'YYYY-MM-DD HH24:MI') AS RENTAL_DATE,
                       TO_CHAR(T.ACTUAL_RETURN,
                           'YYYY-MM-DD HH24:MI') AS RETURN_DATE,
                       T.DISTANCE_KM,
                       T.RENTAL_STATUS
                FROM RESERVATIONS R
                JOIN VEHICLES V
                  ON R.VEHICLE_ID = V.VEHICLE_ID
                LEFT JOIN RENTALS T
                  ON R.RESERVATION_ID = T.RESERVATION_ID
                WHERE R.MEMBER_ID = ?
                  AND R.RESERVATION_STATUS <> 'CANCELLED'
                ORDER BY R.START_TIME DESC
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
                            rs.getString("START_DATE"),
                            rs.getString("END_DATE"),
                            rs.getString("RENTAL_ID"),
                            rs.getString("RENTAL_DATE"),
                            rs.getString("RETURN_DATE"),
                            rs.getBigDecimal("DISTANCE_KM"),
                            convertStatus(
                                    rs.getString("RENTAL_STATUS"))
                    });
                }
            }

            resultLabel.setText(
                    "총 " + tableModel.getRowCount() + "건의 이용 내역");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "대여 내역 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 대여 상태 한글 변환
    private String convertStatus(String status) {

        if (status == null) {
            return "대여 전";
        }

        return switch (status) {
            case "IN_PROGRESS" -> "대여 중";
            case "RETURNED" -> "반납 완료";
            default -> status;
        };
    }

    // 차량 대여 시작
    private void startRental() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this, "대여할 차량을 선택해주세요.");

            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        String reservationId =
                tableModel.getValueAt(row, 0).toString();

        String vehicleId =
                tableModel.getValueAt(row, 1).toString();

        String status =
                tableModel.getValueAt(row, 9).toString();

        if (!"대여 전".equals(status)) {

            JOptionPane.showMessageDialog(
                    this, "이미 대여했거나 반납한 차량입니다.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "예약 번호: " + reservationId
                        + "\n차량 ID: " + vehicleId
                        + "\n차량 대여를 시작하시겠습니까?",
                "차량 대여 확인",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // 차량 행 잠금 및 정비 상태 확인
        String lockSql = """
                SELECT VEHICLE_STATUS
                FROM VEHICLES
                WHERE VEHICLE_ID = ?
                FOR UPDATE
                """;

        // 예약 조건을 만족하는 경우 대여 정보 등록
        String insertSql = """
                INSERT INTO RENTALS (
                    RENTAL_ID,
                    RESERVATION_ID,
                    RENTAL_START,
                    RENTAL_STATUS
                )
                SELECT 'RT' || LPAD(SEQ_RENTAL.NEXTVAL, 6, '0'),
                       R.RESERVATION_ID,
                       SYSDATE,
                       'IN_PROGRESS'
                FROM RESERVATIONS R
                WHERE R.RESERVATION_ID = ?
                  AND R.MEMBER_ID = ?
                  AND R.VEHICLE_ID = ?
                  AND R.RESERVATION_STATUS = 'RESERVED'
                  AND SYSDATE >= R.START_TIME
       
                  AND SYSDATE < R.END_TIME
                  AND NOT EXISTS (
                      SELECT 1
                      FROM RENTALS T
                      WHERE T.RESERVATION_ID = R.RESERVATION_ID
                  )
                  AND NOT EXISTS (
                      SELECT 1
                      FROM RENTALS T
                      JOIN RESERVATIONS R2
                        ON T.RESERVATION_ID = R2.RESERVATION_ID
                      WHERE R2.VEHICLE_ID = R.VEHICLE_ID
                        AND T.RENTAL_STATUS = 'IN_PROGRESS'
                  )
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // 차량 상태 검사
                try (PreparedStatement pstmt =
                             conn.prepareStatement(lockSql)) {

                    pstmt.setString(1, vehicleId);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (!rs.next()
                                || !"AVAILABLE".equals(rs.getString(1))) {

                            conn.rollback();

                            JOptionPane.showMessageDialog(
                                    this, "현재 이용할 수 없는 차량입니다.");

                            return;
                        }
                    }
                }

                // 예약 행 잠금
                String reservationLock = """
                        SELECT RESERVATION_ID
                        FROM RESERVATIONS
                        WHERE RESERVATION_ID = ?
                          AND MEMBER_ID = ?
                        FOR UPDATE
                        """;

                try (PreparedStatement pstmt =
                             conn.prepareStatement(reservationLock)) {

                    pstmt.setString(1, reservationId);
                    pstmt.setString(2, memberId);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (!rs.next()) {

                            conn.rollback();
                            return;
                        }
                    }
                }

                // 대여 정보 저장
                try (PreparedStatement pstmt =
                             conn.prepareStatement(insertSql)) {

                    pstmt.setString(1, reservationId);
                    pstmt.setString(2, memberId);
                    pstmt.setString(3, vehicleId);

                    int result = pstmt.executeUpdate();

                    if (result == 1) {

                        conn.commit();

                        JOptionPane.showMessageDialog(
                                this, "차량 대여가 시작되었습니다.");

                    } else {

                        conn.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "예약 시간이 아니거나 이미 대여 중인 차량입니다.");
                    }
                }

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

            loadRentals();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "차량 대여 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 차량 반납 처리
    private void returnVehicle() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this, "반납할 차량을 선택해주세요.");

            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        String status =
                tableModel.getValueAt(row, 9).toString();

        if (!"대여 중".equals(status)) {

            JOptionPane.showMessageDialog(
                    this, "대여 중인 차량만 반납할 수 있습니다.");

            return;
        }

        String reservationId =
                tableModel.getValueAt(row, 0).toString();

        String rentalId =
                tableModel.getValueAt(row, 5).toString();

        String input = JOptionPane.showInputDialog(
                this, "주행 거리(km)를 입력해주세요.");

        if (input == null) {
            return;
        }

        BigDecimal distance;

        try {

            distance = new BigDecimal(input.trim());

            if (distance.signum() < 0
                    || distance.scale() > 2
                    || distance.compareTo(
                    new BigDecimal("99999999.99")) > 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "올바른 주행 거리를 입력해주세요.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "대여 번호: " + rentalId
                        + "\n주행 거리: " + distance + "km"
                        + "\n차량을 반납하시겠습니까?",
                "차량 반납 확인",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // 대여 상태 및 반납 정보 변경
        String rentalSql = """
                UPDATE RENTALS
                SET ACTUAL_RETURN = SYSDATE,
                    DISTANCE_KM = ?,
                    RENTAL_STATUS = 'RETURNED'
                WHERE RENTAL_ID = ?
                  AND RESERVATION_ID = ?
                  AND RENTAL_STATUS = 'IN_PROGRESS'
                  AND EXISTS (
                      SELECT 1
                      FROM RESERVATIONS R
                      WHERE R.RESERVATION_ID = RENTALS.RESERVATION_ID
                        AND R.MEMBER_ID = ?
                        AND R.RESERVATION_STATUS = 'RESERVED'
                  )
                """;

        // 예약 상태 변경
        String reservationSql = """
                UPDATE RESERVATIONS
                SET RESERVATION_STATUS = 'COMPLETED'
                WHERE RESERVATION_ID = ?
                  AND MEMBER_ID = ?
                  AND RESERVATION_STATUS = 'RESERVED'
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement pstmt1 =
                         conn.prepareStatement(rentalSql);
                 PreparedStatement pstmt2 =
                         conn.prepareStatement(reservationSql)) {

                pstmt1.setBigDecimal(1, distance);
                pstmt1.setString(2, rentalId);
                pstmt1.setString(3, reservationId);
                pstmt1.setString(4, memberId);

                int result1 = pstmt1.executeUpdate();

                pstmt2.setString(1, reservationId);
                pstmt2.setString(2, memberId);

                int result2 = pstmt2.executeUpdate();

                // 두 작업 모두 성공해야 저장
                if (result1 == 1 && result2 == 1) {

                    conn.commit();

                    JOptionPane.showMessageDialog(
                            this,
                            "차량 반납이 완료되었습니다."
                                    + "\n결제 관리에서 결제를 진행해주세요.");

                } else {

                    conn.rollback();

                    JOptionPane.showMessageDialog(
                            this, "차량 반납에 실패했습니다.");
                }

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

            loadRentals();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "차량 반납 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }
}