import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class PaymentFrame extends JPanel {

    private String memberId;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color gray = new Color(100, 116, 139);
    private final Color green = new Color(22, 128, 80);


    public PaymentFrame(String memberId) {

        this.memberId = memberId;

        setLayout(new BorderLayout(0, 20));
        setBackground(background);

        // 상단 제목 영역
        JPanel header = new JPanel(
                new GridLayout(2, 1, 0, 6));

        header.setOpaque(false);

        JLabel titleLabel = new JLabel("결제 관리");

        titleLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 30));

        titleLabel.setForeground(navy);

        JLabel subLabel = new JLabel(
                "차량 이용 요금을 결제하고 결제 내역을 확인할 수 있습니다.");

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
                createButton("새로고침", false);

        JPanel refreshPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 8));

        refreshPanel.setOpaque(false);
        refreshPanel.add(refreshButton);

        infoCard.add(memberPanel, BorderLayout.WEST);
        infoCard.add(refreshPanel, BorderLayout.EAST);

        // 결제 내역 카드
        JPanel resultCard = new JPanel(
                new BorderLayout(0, 15));

        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(createCardBorder());

        JPanel resultHeader = new JPanel(
                new BorderLayout());

        resultHeader.setOpaque(false);

        JLabel resultTitle = new JLabel("나의 결제 내역");

        resultTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        resultTitle.setForeground(navy);

        resultLabel = new JLabel("총 0건의 결제 내역");

        resultLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        resultLabel.setForeground(gray);

        resultHeader.add(resultTitle, BorderLayout.WEST);
        resultHeader.add(resultLabel, BorderLayout.EAST);

        resultCard.add(resultHeader, BorderLayout.NORTH);

        // 결제 내역 테이블
        String[] columns = {
                "결제 번호",
                "대여 번호",
                "예약 번호",
                "차량 ID",
                "차량 번호",
                "결제 금액",
                "결제 수단",
                "결제 일시",
                "결제 상태"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 5) {
                    return BigDecimal.class;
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

        // 컬럼 너비 설정
        int[] widths = {
                110, 110, 110, 75, 100,
                115, 100, 165, 110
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

                        if (value == null || "-".equals(value)) {

                            setText("-");
                            setForeground(gray);

                        } else {

                            setForeground(navy);
                        }

                        return this;
                    }
                };

        for (int i = 0; i < columns.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        // 결제 금액 표시 형식
        table.getColumnModel().getColumn(5)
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
                                    setForeground(navy);

                                } else {

                                    setText("-");
                                    setForeground(gray);
                                }

                                return this;
                            }
                        });

        // 결제 상태별 글자 색상 설정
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

                                    case "결제 완료":
                                        setForeground(green);
                                        break;

                                    case "미결제":
                                        setForeground(new Color(217, 119, 6));
                                        break;

                                    case "결제 대기":
                                        setForeground(blue);
                                        break;

                                    case "결제 실패":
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

        // 하단 결제 버튼 영역
        JPanel bottom = new JPanel(new BorderLayout());

        bottom.setOpaque(false);

        JLabel guide = new JLabel(
                "실제 이용 시간 기준으로 요금이 계산됩니다. (시간 단위 올림 / 모의 결제)");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        guide.setForeground(gray);

        JButton paymentButton =
                createButton("선택 차량 결제", true);

        paymentButton.setPreferredSize(
                new Dimension(170, 42));

        bottom.add(guide, BorderLayout.WEST);
        bottom.add(paymentButton, BorderLayout.EAST);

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
                e -> loadPayments());

        paymentButton.addActionListener(
                e -> processPayment());

        // 화면 실행 시 결제 내역 조회
        loadPayments();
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

        button.setPreferredSize(
                new Dimension(120, 40));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }


    // 결제 내역 조회
    private void loadPayments() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT P.PAYMENT_ID,
                       T.RENTAL_ID,
                       R.RESERVATION_ID,
                       R.VEHICLE_ID,
                       V.VEHICLE_NUMBER,
                       NVL(P.PAYMENT_AMOUNT,
                           ROUND(
                               (R.EXPECTED_FEE /
                                   CEIL((R.END_TIME - R.START_TIME) * 24))
                               * GREATEST(1,
                                   CEIL((T.ACTUAL_RETURN - T.RENTAL_START) * 24)),
                               2
                           )) AS AMOUNT,
                       P.PAYMENT_METHOD,
                       TO_CHAR(P.PAYMENT_DATE,
                           'YYYY-MM-DD HH24:MI') AS PAY_DATE,
                       P.PAYMENT_STATUS
                FROM RENTALS T
                JOIN RESERVATIONS R
                  ON T.RESERVATION_ID = R.RESERVATION_ID
                JOIN VEHICLES V
                  ON R.VEHICLE_ID = V.VEHICLE_ID
                LEFT JOIN PAYMENTS P
                  ON T.RENTAL_ID = P.RENTAL_ID
                WHERE R.MEMBER_ID = ?
                  AND T.RENTAL_STATUS = 'RETURNED'
                ORDER BY T.ACTUAL_RETURN DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, memberId);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                            rs.getString("PAYMENT_ID"),
                            rs.getString("RENTAL_ID"),
                            rs.getString("RESERVATION_ID"),
                            rs.getString("VEHICLE_ID"),
                            rs.getString("VEHICLE_NUMBER"),
                            rs.getBigDecimal("AMOUNT"),
                            convertMethod(
                                    rs.getString("PAYMENT_METHOD")),
                            rs.getString("PAY_DATE"),
                            convertStatus(
                                    rs.getString("PAYMENT_STATUS"))
                    });
                }
            }

            resultLabel.setText(
                    "총 " + tableModel.getRowCount() + "건의 결제 내역");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "결제 내역 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 결제 수단 한글 변환
    private String convertMethod(String method) {

        if (method == null) {
            return "-";
        }

        return switch (method) {
            case "CARD" -> "카드";
            case "BANK_TRANSFER" -> "계좌이체";
            default -> method;
        };
    }

    // 결제 상태 한글 변환
    private String convertStatus(String status) {

        if (status == null) {
            return "미결제";
        }

        return switch (status) {
            case "COMPLETED" -> "결제 완료";
            case "PENDING" -> "결제 대기";
            case "FAILED" -> "결제 실패";
            default -> status;
        };
    }

    // 선택한 대여 건 결제
    private void processPayment() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this, "결제할 차량을 선택해주세요.");

            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        String rentalId =
                tableModel.getValueAt(row, 1).toString();

        String vehicleId =
                tableModel.getValueAt(row, 3).toString();

        BigDecimal amount =
                (BigDecimal) tableModel.getValueAt(row, 5);

        String status =
                tableModel.getValueAt(row, 8).toString();

        // 미결제 건만 신규 결제 가능
        if (!"미결제".equals(status)) {

            JOptionPane.showMessageDialog(
                    this, "이미 결제 기록이 존재하는 차량입니다.");

            return;
        }

        // 결제 수단 선택
        String[] methods = {"카드", "계좌이체"};

        String selectedMethod = (String)
                JOptionPane.showInputDialog(
                        this,
                        "결제 수단을 선택해주세요.",
                        "결제 수단 선택",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        methods,
                        methods[0]);

        if (selectedMethod == null) {
            return;
        }

        String paymentMethod =
                "카드".equals(selectedMethod)
                        ? "CARD" : "BANK_TRANSFER";

        // 결제 정보 확인
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "대여 번호: " + rentalId
                        + "\n차량 ID: " + vehicleId
                        + "\n결제 금액: "
                        + String.format("%,.2f", amount) + "원"
                        + "\n결제 수단: " + selectedMethod
                        + "\n\n모의 결제를 진행하시겠습니까?",
                "결제 확인",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // 대여 행 잠금 및 회원 확인
        String lockSql = """
                SELECT T.RENTAL_ID
                FROM RENTALS T
                JOIN RESERVATIONS R
                  ON T.RESERVATION_ID = R.RESERVATION_ID
                WHERE T.RENTAL_ID = ?
                  AND R.MEMBER_ID = ?
                  AND T.RENTAL_STATUS = 'RETURNED'
                  AND R.RESERVATION_STATUS = 'COMPLETED'
                FOR UPDATE OF T.RENTAL_STATUS
                """;

        // 결제 정보 등록
        String insertSql = """
                INSERT INTO PAYMENTS (
                    PAYMENT_ID,
                    RENTAL_ID,
                    PAYMENT_AMOUNT,
                    PAYMENT_METHOD,
                    PAYMENT_DATE,
                    PAYMENT_STATUS
                )
                SELECT 'P' || LPAD(SEQ_PAYMENT.NEXTVAL, 6, '0'),
                       T.RENTAL_ID,
                       ROUND(
                           (R.EXPECTED_FEE /
                               CEIL((R.END_TIME - R.START_TIME) * 24))
                           * GREATEST(1,
                               CEIL((T.ACTUAL_RETURN - T.RENTAL_START) * 24)),
                           2
                       ),
                       ?,
                       SYSDATE,
                       'COMPLETED'
                FROM RENTALS T
                JOIN RESERVATIONS R
                  ON T.RESERVATION_ID = R.RESERVATION_ID
                WHERE T.RENTAL_ID = ?
                  AND R.MEMBER_ID = ?
                  AND T.RENTAL_STATUS = 'RETURNED'
                  AND R.RESERVATION_STATUS = 'COMPLETED'
                  AND ROUND(
                     (R.EXPECTED_FEE /
                         CEIL((R.END_TIME - R.START_TIME) * 24))
                     * GREATEST(1,
                         CEIL((T.ACTUAL_RETURN - T.RENTAL_START) * 24)),
                     2
                  ) = ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM PAYMENTS P
                      WHERE P.RENTAL_ID = T.RENTAL_ID
                  )
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // 결제 대상 확인 및 행 잠금
                try (PreparedStatement pstmt =
                             conn.prepareStatement(lockSql)) {

                    pstmt.setString(1, rentalId);
                    pstmt.setString(2, memberId);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (!rs.next()) {

                            conn.rollback();

                            JOptionPane.showMessageDialog(
                                    this, "결제할 수 없는 대여 건입니다.");

                            return;
                        }
                    }
                }

                // 결제 정보 저장
                try (PreparedStatement pstmt =
                             conn.prepareStatement(insertSql)) {

                    pstmt.setString(1, paymentMethod);
                    pstmt.setString(2, rentalId);
                    pstmt.setString(3, memberId);
                    pstmt.setBigDecimal(4, amount);

                    int result = pstmt.executeUpdate();

                    if (result == 1) {

                        conn.commit();

                        JOptionPane.showMessageDialog(
                                this,
                                "결제가 완료되었습니다."
                                        + "\n결제 금액: "
                                        + String.format("%,.2f", amount)
                                        + "원");

                    } else {

                        conn.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "이미 결제되었거나 결제 정보가 변경되었습니다.");
                    }
                }

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

            loadPayments();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "결제 처리 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }
}