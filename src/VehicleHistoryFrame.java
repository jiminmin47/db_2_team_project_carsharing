import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class VehicleHistoryFrame extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> vehicleBox;
    private JComboBox<String> statusBox;
    private JLabel resultLabel;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color gray = new Color(100, 116, 139);
    private final Color green = new Color(22, 128, 80);
    private final Color orange = new Color(217, 119, 6);


    public VehicleHistoryFrame() {

        setLayout(new BorderLayout(0, 20));
        setBackground(background);

        // 상단 제목 영역
        JPanel header = new JPanel(
                new GridLayout(2, 1, 0, 6));

        header.setOpaque(false);

        JLabel titleLabel = new JLabel("차량 상태 변경 이력");

        titleLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 30));

        titleLabel.setForeground(navy);

        JLabel subLabel = new JLabel(
                "연쇄 트리거에 의해 자동 저장된 차량 상태 변경 이력을 조회합니다.");

        subLabel.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        subLabel.setForeground(gray);

        header.add(titleLabel);
        header.add(subLabel);

        add(header, BorderLayout.NORTH);

        // 검색 조건 카드
        JPanel searchCard = new JPanel(
                new BorderLayout(0, 18));

        searchCard.setBackground(Color.WHITE);
        searchCard.setBorder(createCardBorder());

        JLabel searchTitle = new JLabel("이력 검색 조건");

        searchTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        searchTitle.setForeground(navy);

        searchCard.add(searchTitle, BorderLayout.NORTH);

        // 검색 조건 입력란
        vehicleBox = new JComboBox<>();
        vehicleBox.addItem("전체");

        statusBox = new JComboBox<>(new String[]{
                "전체", "이용 가능", "정비 중"
        });

        JPanel searchFields = new JPanel(
                new GridLayout(1, 2, 20, 0));

        searchFields.setOpaque(false);

        addSearchField(searchFields, "차량 ID", vehicleBox);
        addSearchField(searchFields, "변경 후 상태", statusBox);

        JButton searchButton =
                createButton("이력 검색", blue, Color.WHITE);

        JButton resetButton =
                createButton("초기화",
                        new Color(226, 232, 240), navy);

        JPanel searchButtons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        searchButtons.setOpaque(false);

        searchButtons.add(resetButton);
        searchButtons.add(searchButton);

        JPanel searchBody = new JPanel(
                new BorderLayout(0, 15));

        searchBody.setOpaque(false);

        searchBody.add(searchFields, BorderLayout.CENTER);
        searchBody.add(searchButtons, BorderLayout.SOUTH);

        searchCard.add(searchBody, BorderLayout.CENTER);

        // 상태 변경 이력 카드
        JPanel resultCard = new JPanel(
                new BorderLayout(0, 15));

        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(createCardBorder());

        JPanel resultHeader = new JPanel(
                new BorderLayout());

        resultHeader.setOpaque(false);

        JLabel resultTitle = new JLabel("차량 상태 변경 내역");

        resultTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        resultTitle.setForeground(navy);

        resultLabel = new JLabel("총 0건의 상태 변경 이력");

        resultLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        resultLabel.setForeground(gray);

        resultHeader.add(resultTitle, BorderLayout.WEST);
        resultHeader.add(resultLabel, BorderLayout.EAST);

        resultCard.add(resultHeader, BorderLayout.NORTH);

        // 상태 변경 이력 테이블
        String[] columns = {
                "이력 번호",
                "차량 ID",
                "차량 번호",
                "변경 전 상태",
                "변경 후 상태",
                "변경 일시",
                "변경 사유"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 0) {
                    return java.math.BigDecimal.class;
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
                80, 80, 110, 120,
                120, 200, 280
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

        // 변경 전·후 상태 색상 구분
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

                            case "이용 가능":
                                setForeground(green);
                                break;

                            case "정비 중":
                                setForeground(orange);
                                break;

                            default:
                                setForeground(gray);
                        }

                        return this;
                    }
                };

        table.getColumnModel().getColumn(3)
                .setCellRenderer(statusRenderer);

        table.getColumnModel().getColumn(4)
                .setCellRenderer(statusRenderer);

        // 변경 사유 왼쪽 정렬 및 툴팁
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

                        setText(value == null
                                ? "-" : value.toString());

                        setToolTipText(value == null
                                ? null : value.toString());

                        setForeground(navy);

                        return this;
                    }
                };

        table.getColumnModel().getColumn(6)
                .setCellRenderer(reasonRenderer);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)));

        scrollPane.getViewport().setBackground(Color.WHITE);

        resultCard.add(scrollPane, BorderLayout.CENTER);

        // 하단 영역
        JPanel bottom = new JPanel(
                new BorderLayout(0, 15));

        bottom.setOpaque(false);

        JPanel actionPanel = new JPanel(
                new BorderLayout());

        actionPanel.setOpaque(false);

        JLabel guide = new JLabel(
                "차량 상태 변경 이력은 자동으로 기록되며 수정할 수 없습니다.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        guide.setForeground(gray);

        JButton refreshButton =
                createButton("새로고침", blue, Color.WHITE);

        actionPanel.add(guide, BorderLayout.WEST);
        actionPanel.add(refreshButton, BorderLayout.EAST);

        bottom.add(actionPanel, BorderLayout.NORTH);

        // 연쇄 트리거 안내 영역
        JPanel triggerPanel = new JPanel(
                new GridLayout(3, 1, 0, 6));

        triggerPanel.setBackground(
                new Color(238, 242, 255));

        triggerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 15, 12, 15));

        JLabel triggerTitle = new JLabel(
                "연쇄 트리거 동작 과정");

        triggerTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        triggerTitle.setForeground(blue);

        JLabel triggerFlow = new JLabel(
                "정비 등록 및 완료 처리 → 차량 상태 자동 변경 → 상태 변경 이력 자동 저장");

        triggerFlow.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        triggerFlow.setForeground(navy);

        JLabel triggerGuide = new JLabel(
                "차량 상태가 실제로 변경된 경우에만 이력이 기록됩니다.");

        triggerGuide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        triggerGuide.setForeground(gray);

        triggerPanel.add(triggerTitle);
        triggerPanel.add(triggerFlow);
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

        // 기존 버튼 이벤트 연결
        searchButton.addActionListener(
                e -> loadHistory());

        resetButton.addActionListener(e -> {

            vehicleBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(0);

            loadHistory();
        });

        refreshButton.addActionListener(e -> {

            loadVehicles();
            loadHistory();
        });

        // 초기 데이터 조회
        loadVehicles();
        loadHistory();
    }

    // 검색 조건 입력란 디자인
    private void addSearchField(
            JPanel panel, String label,
            JComboBox<String> comboBox) {

        JPanel fieldPanel = new JPanel(
                new BorderLayout(0, 7));

        fieldPanel.setOpaque(false);

        JLabel textLabel = new JLabel(label);

        textLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        textLabel.setForeground(navy);

        comboBox.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        comboBox.setBackground(
                new Color(248, 250, 252));

        comboBox.setForeground(navy);

        comboBox.setPreferredSize(
                new Dimension(200, 40));

        fieldPanel.add(textLabel, BorderLayout.NORTH);
        fieldPanel.add(comboBox, BorderLayout.CENTER);

        panel.add(fieldPanel);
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


    // 차량 목록 조회
    private void loadVehicles() {

        String selected =
                (String) vehicleBox.getSelectedItem();

        vehicleBox.removeAllItems();
        vehicleBox.addItem("전체");

        String sql = """
                SELECT VEHICLE_ID
                FROM VEHICLES
                ORDER BY VEHICLE_ID
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt =
                     conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                vehicleBox.addItem(
                        rs.getString("VEHICLE_ID"));
            }

            if (selected != null) {

                vehicleBox.setSelectedItem(selected);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "차량 목록 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 차량 상태 변경 이력 조회
    private void loadHistory() {

        tableModel.setRowCount(0);

        String vehicleId =
                (String) vehicleBox.getSelectedItem();

        String selectedStatus =
                (String) statusBox.getSelectedItem();

        if ("전체".equals(vehicleId)) {
            vehicleId = null;
        }

        String status = null;

        if ("이용 가능".equals(selectedStatus)) {

            status = "AVAILABLE";

        } else if ("정비 중".equals(selectedStatus)) {

            status = "MAINTENANCE";
        }

        String sql = """
                SELECT H.HISTORY_ID,
                       H.VEHICLE_ID,
                       V.VEHICLE_NUMBER,
                       H.OLD_STATUS,
                       H.NEW_STATUS,
                       TO_CHAR(H.CHANGED_AT,
                           'YYYY-MM-DD HH24:MI:SS') AS CHANGE_TIME,
                       H.CHANGE_REASON
                FROM VEHICLE_STATUS_HISTORY H
                JOIN VEHICLES V
                  ON H.VEHICLE_ID = V.VEHICLE_ID
                WHERE (? IS NULL OR H.VEHICLE_ID = ?)
                  AND (? IS NULL OR H.NEW_STATUS = ?)
                ORDER BY H.CHANGED_AT DESC,
                         H.HISTORY_ID DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt =
                     conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicleId);
            pstmt.setString(2, vehicleId);

            pstmt.setString(3, status);
            pstmt.setString(4, status);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                            rs.getBigDecimal("HISTORY_ID"),
                            rs.getString("VEHICLE_ID"),
                            rs.getString("VEHICLE_NUMBER"),
                            convertStatus(
                                    rs.getString("OLD_STATUS")),
                            convertStatus(
                                    rs.getString("NEW_STATUS")),
                            rs.getString("CHANGE_TIME"),
                            rs.getString("CHANGE_REASON")
                    });
                }
            }

            resultLabel.setText(
                    "총 " + tableModel.getRowCount()
                            + "건의 상태 변경 이력");

        } catch (SQLException e) {

            resultLabel.setText("조회 실패");

            JOptionPane.showMessageDialog(
                    this, "상태 변경 이력 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 차량 상태 한글 변환
    private String convertStatus(String status) {

        if (status == null) {
            return "-";
        }

        return switch (status) {

            case "AVAILABLE" -> "이용 가능";

            case "MAINTENANCE" -> "정비 중";

            default -> status;
        };
    }
}