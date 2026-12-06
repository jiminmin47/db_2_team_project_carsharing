import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MaintenanceFrame extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusBox;
    private JLabel resultLabel;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color gray = new Color(100, 116, 139);
    private final Color green = new Color(22, 128, 80);
    private final Color orange = new Color(217, 119, 6);


    public MaintenanceFrame() {

        setLayout(new BorderLayout(0, 20));
        setBackground(background);

        // 상단 제목 영역
        JPanel header = new JPanel(
                new GridLayout(2, 1, 0, 6));

        header.setOpaque(false);

        JLabel titleLabel = new JLabel("정비 관리");

        titleLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 30));

        titleLabel.setForeground(navy);

        JLabel subLabel = new JLabel(
                "차량 정비 내역을 조회하고 정비 등록 및 완료 처리를 할 수 있습니다.");

        subLabel.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        subLabel.setForeground(gray);

        header.add(titleLabel);
        header.add(subLabel);

        add(header, BorderLayout.NORTH);

        // 정비 검색 조건 카드
        JPanel searchCard = new JPanel(
                new BorderLayout(0, 18));

        searchCard.setBackground(Color.WHITE);
        searchCard.setBorder(createCardBorder());

        JLabel searchTitle = new JLabel("정비 검색 조건");

        searchTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        searchTitle.setForeground(navy);

        searchCard.add(searchTitle, BorderLayout.NORTH);

        // 정비 상태 선택란
        statusBox = new JComboBox<>(new String[]{
                "전체", "정비 중", "정비 완료"
        });

        statusBox.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        statusBox.setBackground(
                new Color(248, 250, 252));

        statusBox.setForeground(navy);

        statusBox.setPreferredSize(
                new Dimension(250, 40));

        JLabel statusLabel = new JLabel("정비 상태");

        statusLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        statusLabel.setForeground(navy);

        JPanel statusPanel = new JPanel(
                new BorderLayout(0, 7));

        statusPanel.setOpaque(false);

        statusPanel.add(statusLabel, BorderLayout.NORTH);
        statusPanel.add(statusBox, BorderLayout.CENTER);

        // 검색 버튼 영역
        JButton searchButton =
                createButton("정비 검색", blue, Color.WHITE);

        JButton refreshButton =
                createButton("새로고침",
                        new Color(226, 232, 240), navy);

        JPanel searchButtons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        searchButtons.setOpaque(false);

        searchButtons.add(refreshButton);
        searchButtons.add(searchButton);

        JPanel searchBody = new JPanel(
                new BorderLayout(0, 15));

        searchBody.setOpaque(false);

        searchBody.add(statusPanel, BorderLayout.CENTER);
        searchBody.add(searchButtons, BorderLayout.SOUTH);

        searchCard.add(searchBody, BorderLayout.CENTER);

        // 정비 내역 카드
        JPanel resultCard = new JPanel(
                new BorderLayout(0, 15));

        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(createCardBorder());

        JPanel resultHeader = new JPanel(
                new BorderLayout());

        resultHeader.setOpaque(false);

        JLabel resultTitle = new JLabel("차량 정비 내역");

        resultTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        resultTitle.setForeground(navy);

        resultLabel = new JLabel("총 0건의 정비 내역");

        resultLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        resultLabel.setForeground(gray);

        resultHeader.add(resultTitle, BorderLayout.WEST);
        resultHeader.add(resultLabel, BorderLayout.EAST);

        resultCard.add(resultHeader, BorderLayout.NORTH);

        // 정비 내역 테이블
        String[] columns = {
                "정비 번호",
                "차량 ID",
                "차량 번호",
                "정비 사유",
                "정비 시작 일시",
                "정비 완료 일시",
                "정비 상태",
                "현재 차량 상태"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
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
                100, 75, 100, 230,
                155, 155, 100, 110
        };

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        // 일반 데이터 가운데 정렬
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

                        setText(value == null
                                ? "-" : value.toString());

                        setForeground(navy);

                        return this;
                    }
                };

        for (int i = 0; i < columns.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        // 정비 사유 왼쪽 정렬
        javax.swing.table.DefaultTableCellRenderer reasonRenderer =
                new javax.swing.table.DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table, Object value,
                            boolean isSelected, boolean hasFocus,
                            int row, int column) {

                        super.getTableCellRendererComponent(
                                table, value, isSelected,
                                hasFocus, row, column);

                        setHorizontalAlignment(SwingConstants.LEFT);

                        setBorder(BorderFactory.createEmptyBorder(
                                0, 8, 0, 8));

                        setToolTipText(value == null
                                ? null : value.toString());

                        return this;
                    }
                };

        table.getColumnModel().getColumn(3)
                .setCellRenderer(reasonRenderer);

        // 정비 상태 및 차량 상태 색상 구분
        javax.swing.table.DefaultTableCellRenderer statusRenderer =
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

                            case "정비 중":
                                setForeground(orange);
                                break;

                            case "정비 완료":
                            case "이용 가능":
                                setForeground(green);
                                break;

                            default:
                                setForeground(navy);
                        }

                        return this;
                    }
                };

        table.getColumnModel().getColumn(6)
                .setCellRenderer(statusRenderer);

        table.getColumnModel().getColumn(7)
                .setCellRenderer(statusRenderer);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)));

        scrollPane.getViewport().setBackground(Color.WHITE);

        resultCard.add(scrollPane, BorderLayout.CENTER);

        // 하단 정비 관리 버튼 영역
        JPanel bottom = new JPanel(
                new BorderLayout(0, 15));

        bottom.setOpaque(false);

        JPanel actionPanel = new JPanel(
                new BorderLayout());

        actionPanel.setOpaque(false);

        JLabel guide = new JLabel(
                "완료 처리할 정비 내역을 목록에서 선택해주세요.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        guide.setForeground(gray);

        JButton addButton =
                createButton("정비 등록", blue, Color.WHITE);

        JButton completeButton =
                createButton("정비 완료 처리", green, Color.WHITE);

        completeButton.setPreferredSize(
                new Dimension(160, 42));

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttonPanel.setOpaque(false);

        buttonPanel.add(addButton);
        buttonPanel.add(completeButton);

        actionPanel.add(guide, BorderLayout.WEST);
        actionPanel.add(buttonPanel, BorderLayout.EAST);

        bottom.add(actionPanel, BorderLayout.NORTH);

        // 연쇄 트리거 안내 영역
        JPanel triggerPanel = new JPanel(
                new GridLayout(2, 1, 0, 6));

        triggerPanel.setBackground(
                new Color(238, 242, 255));

        triggerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 15, 12, 15));

        JLabel triggerTitle = new JLabel("연쇄 트리거 적용");

        triggerTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        triggerTitle.setForeground(blue);

        JLabel triggerGuide = new JLabel(
                "정비 내역에 따라 차량 상태가 자동으로 변경되며, 상태 변경 이력이 기록됩니다.");

        triggerGuide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        triggerGuide.setForeground(gray);

        triggerPanel.add(triggerTitle);
        triggerPanel.add(triggerGuide);

        bottom.add(triggerPanel, BorderLayout.CENTER);

        resultCard.add(bottom, BorderLayout.SOUTH);

        // 중앙 화면 구성
        JPanel center = new JPanel(
                new BorderLayout(0, 20));

        center.setOpaque(false);

        center.add(searchCard, BorderLayout.NORTH);
        center.add(resultCard, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // 기존 기능 이벤트 연결
        searchButton.addActionListener(
                e -> loadMaintenance());

        refreshButton.addActionListener(e -> {

            statusBox.setSelectedIndex(0);

            loadMaintenance();
        });

        addButton.addActionListener(
                e -> registerMaintenance());

        completeButton.addActionListener(
                e -> completeMaintenance());

        // 화면 실행 시 정비 내역 조회
        loadMaintenance();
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
    private JButton createButton(
            String text, Color bg, Color fg) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        button.setBackground(bg);
        button.setForeground(fg);

        button.setPreferredSize(
                new Dimension(120, 42));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }


    // 정비 내역 조회
    private void loadMaintenance() {

        tableModel.setRowCount(0);

        String selectedStatus =
                (String) statusBox.getSelectedItem();

        String status = null;

        if ("정비 중".equals(selectedStatus)) {

            status = "IN_PROGRESS";

        } else if ("정비 완료".equals(selectedStatus)) {

            status = "COMPLETED";
        }

        String sql = """
                SELECT M.MAINTENANCE_ID,
                       M.VEHICLE_ID,
                       V.VEHICLE_NUMBER,
                       M.MAINTENANCE_REASON,
                       TO_CHAR(M.START_DATE,
                           'YYYY-MM-DD HH24:MI') AS START_DAY,
                       TO_CHAR(M.COMPLETION_DATE,
                           'YYYY-MM-DD HH24:MI') AS COMPLETE_DAY,
                       M.MAINTENANCE_STATUS,
                       V.VEHICLE_STATUS
                FROM MAINTENANCE_RECORDS M
                JOIN VEHICLES V
                  ON M.VEHICLE_ID = V.VEHICLE_ID
                WHERE (? IS NULL OR M.MAINTENANCE_STATUS = ?)
                ORDER BY M.START_DATE DESC,
                         M.MAINTENANCE_ID DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setString(2, status);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                            rs.getString("MAINTENANCE_ID"),
                            rs.getString("VEHICLE_ID"),
                            rs.getString("VEHICLE_NUMBER"),
                            rs.getString("MAINTENANCE_REASON"),
                            rs.getString("START_DAY"),
                            rs.getString("COMPLETE_DAY"),
                            convertMaintenanceStatus(
                                    rs.getString("MAINTENANCE_STATUS")),
                            convertVehicleStatus(
                                    rs.getString("VEHICLE_STATUS"))
                    });
                }
            }

            resultLabel.setText(
                    "총 " + tableModel.getRowCount() + "건의 정비 내역");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "정비 내역 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 정비 상태 한글 변환
    private String convertMaintenanceStatus(String status) {

        return switch (status) {

            case "IN_PROGRESS" -> "정비 중";

            case "COMPLETED" -> "정비 완료";

            default -> status;
        };
    }

    // 차량 상태 한글 변환
    private String convertVehicleStatus(String status) {

        return switch (status) {

            case "AVAILABLE" -> "이용 가능";

            case "MAINTENANCE" -> "정비 중";

            default -> status;
        };
    }

    // 정비 등록 화면
    private void registerMaintenance() {

        JComboBox<String> vehicleBox = new JComboBox<>();

        // 현재 대여 중인 차량은 선택 목록에서 제외
        String vehicleSql = """
                SELECT V.VEHICLE_ID,
                       V.VEHICLE_NUMBER,
                       V.VEHICLE_STATUS
                FROM VEHICLES V
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM RENTALS T
                    JOIN RESERVATIONS R
                      ON T.RESERVATION_ID = R.RESERVATION_ID
                    WHERE R.VEHICLE_ID = V.VEHICLE_ID
                      AND T.RENTAL_STATUS = 'IN_PROGRESS'
                )
                ORDER BY V.VEHICLE_ID
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt =
                     conn.prepareStatement(vehicleSql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                vehicleBox.addItem(
                        rs.getString("VEHICLE_ID")
                                + " - "
                                + rs.getString("VEHICLE_NUMBER")
                                + " ("
                                + convertVehicleStatus(
                                rs.getString("VEHICLE_STATUS"))
                                + ")");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "차량 목록 조회 중 오류가 발생했습니다.");

            e.printStackTrace();

            return;
        }

        if (vehicleBox.getItemCount() == 0) {

            JOptionPane.showMessageDialog(
                    this, "정비를 등록할 수 있는 차량이 없습니다.");

            return;
        }

        JTextArea reasonArea = new JTextArea(5, 25);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);

        JPanel formPanel = new JPanel(
                new BorderLayout(10, 10));

        JPanel vehiclePanel = new JPanel(
                new BorderLayout(10, 10));

        vehiclePanel.add(
                new JLabel("정비 차량"), BorderLayout.WEST);

        vehiclePanel.add(
                vehicleBox, BorderLayout.CENTER);

        JPanel reasonPanel = new JPanel(
                new BorderLayout(5, 5));

        reasonPanel.add(
                new JLabel("정비 사유"), BorderLayout.NORTH);

        reasonPanel.add(
                new JScrollPane(reasonArea), BorderLayout.CENTER);

        formPanel.add(vehiclePanel, BorderLayout.NORTH);
        formPanel.add(reasonPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                "신규 정비 등록",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String selectedVehicle =
                (String) vehicleBox.getSelectedItem();

        String vehicleId =
                selectedVehicle.split(" - ", 2)[0];

        String reason = reasonArea.getText().trim();

        if (reason.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "정비 사유를 입력해주세요.");

            return;
        }

        if (reason.length() > 500) {

            JOptionPane.showMessageDialog(
                    this, "정비 사유는 500자 이내로 입력해주세요.");

            return;
        }

        saveMaintenance(vehicleId, reason);
    }

    // 정비 정보 저장
    private void saveMaintenance(
            String vehicleId, String reason) {

        // 차량 행 잠금
        String lockSql = """
                SELECT VEHICLE_ID
                FROM VEHICLES
                WHERE VEHICLE_ID = ?
                FOR UPDATE
                """;

        // 현재 대여 중인지 다시 확인
        String checkSql = """
                SELECT COUNT(*)
                FROM RENTALS T
                JOIN RESERVATIONS R
                  ON T.RESERVATION_ID = R.RESERVATION_ID
                WHERE R.VEHICLE_ID = ?
                  AND T.RENTAL_STATUS = 'IN_PROGRESS'
                """;

        // 정비 정보 등록
        String insertSql = """
                INSERT INTO MAINTENANCE_RECORDS (
                    MAINTENANCE_ID,
                    VEHICLE_ID,
                    MAINTENANCE_REASON,
                    START_DATE,
                    COMPLETION_DATE,
                    MAINTENANCE_STATUS
                )
                VALUES (
                    'MT' || LPAD(SEQ_MAINTENANCE.NEXTVAL, 6, '0'),
                    ?,
                    ?,
                    SYSDATE,
                    NULL,
                    'IN_PROGRESS'
                )
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // 차량 존재 여부 확인 및 잠금
                try (PreparedStatement pstmt =
                             conn.prepareStatement(lockSql)) {

                    pstmt.setString(1, vehicleId);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (!rs.next()) {

                            conn.rollback();

                            JOptionPane.showMessageDialog(
                                    this, "차량이 존재하지 않습니다.");

                            return;
                        }
                    }
                }

                // 대여 중인 차량은 정비 등록 제한
                try (PreparedStatement pstmt =
                             conn.prepareStatement(checkSql)) {

                    pstmt.setString(1, vehicleId);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {

                            conn.rollback();

                            JOptionPane.showMessageDialog(
                                    this,
                                    "현재 대여 중인 차량은 정비할 수 없습니다.");

                            return;
                        }
                    }
                }

                // 정비 정보 INSERT
                try (PreparedStatement pstmt =
                             conn.prepareStatement(insertSql)) {

                    pstmt.setString(1, vehicleId);
                    pstmt.setString(2, reason);

                    int result = pstmt.executeUpdate();

                    if (result == 1) {

                        conn.commit();

                        JOptionPane.showMessageDialog(
                                this,
                                "정비가 등록되었습니다."
                                        + "\n차량 상태는 트리거에 의해 자동으로 변경됩니다.");

                    } else {

                        conn.rollback();

                        JOptionPane.showMessageDialog(
                                this, "정비 등록에 실패했습니다.");
                    }
                }

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

            statusBox.setSelectedIndex(0);

            loadMaintenance();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "정비 등록 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 정비 완료 처리
    private void completeMaintenance() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this, "완료 처리할 정비 내역을 선택해주세요.");

            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        String maintenanceId =
                tableModel.getValueAt(row, 0).toString();

        String vehicleId =
                tableModel.getValueAt(row, 1).toString();

        String status =
                tableModel.getValueAt(row, 6).toString();

        if (!"정비 중".equals(status)) {

            JOptionPane.showMessageDialog(
                    this, "이미 완료된 정비 내역입니다.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "정비 번호: " + maintenanceId
                        + "\n차량 ID: " + vehicleId
                        + "\n\n정비 완료 처리를 하시겠습니까?",
                "정비 완료 확인",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String lockSql = """
                SELECT VEHICLE_ID
                FROM VEHICLES
                WHERE VEHICLE_ID = ?
                FOR UPDATE
                """;

        // 정비 상태 및 완료 시간 수정
        String updateSql = """
                UPDATE MAINTENANCE_RECORDS
                SET MAINTENANCE_STATUS = 'COMPLETED',
                    COMPLETION_DATE = SYSDATE
                WHERE MAINTENANCE_ID = ?
                  AND VEHICLE_ID = ?
                  AND MAINTENANCE_STATUS = 'IN_PROGRESS'
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // 동일 차량의 정비 처리 동시 실행 방지
                try (PreparedStatement pstmt =
                             conn.prepareStatement(lockSql)) {

                    pstmt.setString(1, vehicleId);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (!rs.next()) {

                            conn.rollback();

                            JOptionPane.showMessageDialog(
                                    this, "차량이 존재하지 않습니다.");

                            return;
                        }
                    }
                }

                // 정비 정보 UPDATE
                try (PreparedStatement pstmt =
                             conn.prepareStatement(updateSql)) {

                    pstmt.setString(1, maintenanceId);
                    pstmt.setString(2, vehicleId);

                    int result = pstmt.executeUpdate();

                    if (result == 1) {

                        conn.commit();

                        JOptionPane.showMessageDialog(
                                this,
                                "정비 완료 처리가 되었습니다."
                                        + "\n차량 상태는 남은 정비 내역에 따라 자동으로 변경됩니다.");

                    } else {

                        conn.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "이미 완료되었거나 정비 정보가 변경되었습니다.");
                    }
                }

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

            loadMaintenance();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "정비 완료 처리 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }
}