import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class VehicleManageFrame extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;

    private JComboBox<String> regionBox;
    private JComboBox<String> statusBox;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color gray = new Color(100, 116, 139);
    private final Color green = new Color(22, 128, 80);
    private final Color red = new Color(220, 38, 38);
    private final Color orange = new Color(217, 119, 6);


    public VehicleManageFrame() {

        setLayout(new BorderLayout(0, 20));
        setBackground(background);

        // 상단 제목 영역
        JPanel header = new JPanel(
                new GridLayout(2, 1, 0, 6));

        header.setOpaque(false);

        JLabel titleLabel = new JLabel("차량 관리");

        titleLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 30));

        titleLabel.setForeground(navy);

        JLabel subLabel = new JLabel(
                "전체 차량을 조회하고 차량 정보를 관리할 수 있습니다.");

        subLabel.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        subLabel.setForeground(gray);

        header.add(titleLabel);
        header.add(subLabel);

        add(header, BorderLayout.NORTH);

        // 차량 검색 조건 카드
        JPanel searchCard = new JPanel(
                new BorderLayout(0, 18));

        searchCard.setBackground(Color.WHITE);
        searchCard.setBorder(createCardBorder());

        JLabel searchTitle = new JLabel("차량 검색 조건");

        searchTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        searchTitle.setForeground(navy);

        searchCard.add(searchTitle, BorderLayout.NORTH);

        // 검색 조건 입력란
        regionBox = new JComboBox<>();
        regionBox.addItem("전체");

        statusBox = new JComboBox<>(new String[]{
                "전체", "이용 가능", "정비 중"
        });

        JPanel searchFields = new JPanel(
                new GridLayout(1, 2, 20, 0));

        searchFields.setOpaque(false);

        addSearchField(searchFields, "지역", regionBox);
        addSearchField(searchFields, "차량 상태", statusBox);

        JButton searchButton =
                createButton("차량 검색", blue, Color.WHITE);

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

        // 차량 목록 카드
        JPanel resultCard = new JPanel(
                new BorderLayout(0, 15));

        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(createCardBorder());

        JPanel resultHeader = new JPanel(
                new BorderLayout());

        resultHeader.setOpaque(false);

        JLabel resultTitle = new JLabel("전체 차량 목록");

        resultTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        resultTitle.setForeground(navy);

        resultLabel = new JLabel("총 0대의 차량");

        resultLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        resultLabel.setForeground(gray);

        resultHeader.add(resultTitle, BorderLayout.WEST);
        resultHeader.add(resultLabel, BorderLayout.EAST);

        resultCard.add(resultHeader, BorderLayout.NORTH);

        // 차량 목록 테이블
        String[] columns = {
                "차량 ID",
                "지역 ID",
                "지역",
                "차량 번호",
                "차량 종류",
                "제조사",
                "연식",
                "연료 종류",
                "좌석 수",
                "시간당 요금",
                "차량 상태"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 6 || column == 8) {
                    return Integer.class;
                }

                if (column == 9) {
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
                80, 80, 70, 110, 95, 100,
                65, 100, 70, 120, 100
        };

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        // 일반 데이터 가운데 정렬
        javax.swing.table.DefaultTableCellRenderer centerRenderer =
                new javax.swing.table.DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER);

        for (int i = 0; i < columns.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        // 시간당 요금 표시 형식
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

                                if (value instanceof Number) {

                                    java.text.DecimalFormat format =
                                            new java.text.DecimalFormat("#,##0.##");

                                    setText(format.format(value) + "원");

                                } else {

                                    setText("-");
                                }

                                setForeground(navy);

                                return this;
                            }
                        });

        // 차량 상태별 글자 색상
        table.getColumnModel().getColumn(10)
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

                                    case "이용 가능":
                                        setForeground(green);
                                        break;

                                    case "정비 중":
                                        setForeground(orange);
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

        // 하단 차량 관리 버튼 영역
        JPanel bottom = new JPanel(new BorderLayout());

        bottom.setOpaque(false);

        JLabel guide = new JLabel(
                "관리할 차량을 목록에서 선택해주세요.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        guide.setForeground(gray);

        JButton addButton =
                createButton("차량 등록", blue, Color.WHITE);

        JButton editButton =
                createButton("차량 수정",
                        new Color(226, 232, 240), navy);

        JButton deleteButton =
                createButton("차량 삭제", red, Color.WHITE);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttonPanel.setOpaque(false);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        bottom.add(guide, BorderLayout.WEST);
        bottom.add(buttonPanel, BorderLayout.EAST);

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
                e -> loadVehicles());

        resetButton.addActionListener(e -> {

            regionBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(0);

            loadVehicles();
        });

        addButton.addActionListener(
                e -> showVehicleForm(false));

        editButton.addActionListener(
                e -> showVehicleForm(true));

        deleteButton.addActionListener(
                e -> deleteVehicle());

        // 화면 실행 시 데이터 조회
        loadRegions(regionBox);
        loadVehicles();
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


    // 지역 목록 조회
    private void loadRegions(JComboBox<String> box) {

        String sql = """
                SELECT REGION_ID, REGION_NAME
                FROM REGIONS
                ORDER BY REGION_ID
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                box.addItem(
                        rs.getString("REGION_ID")
                                + " - "
                                + rs.getString("REGION_NAME"));
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "지역 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 차량 목록 조회
    private void loadVehicles() {

        tableModel.setRowCount(0);

        String region = (String) regionBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();

        String regionId = null;
        String vehicleStatus = null;

        if (region != null && !"전체".equals(region)) {

            regionId = region.split(" - ", 2)[0];
        }

        if ("이용 가능".equals(status)) {

            vehicleStatus = "AVAILABLE";

        } else if ("정비 중".equals(status)) {

            vehicleStatus = "MAINTENANCE";
        }

        String sql = """
                SELECT V.VEHICLE_ID,
                       V.REGION_ID,
                       R.REGION_NAME,
                       V.VEHICLE_NUMBER,
                       V.VEHICLE_TYPE,
                       V.MANUFACTURER,
                       V.MODEL_YEAR,
                       V.FUEL_TYPE,
                       V.SEAT_CAPACITY,
                       V.HOURLY_RATE,
                       V.VEHICLE_STATUS
                FROM VEHICLES V
                JOIN REGIONS R
                  ON V.REGION_ID = R.REGION_ID
                WHERE (? IS NULL OR V.REGION_ID = ?)
                  AND (? IS NULL OR V.VEHICLE_STATUS = ?)
                ORDER BY V.VEHICLE_ID
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, regionId);
            pstmt.setString(2, regionId);

            pstmt.setString(3, vehicleStatus);
            pstmt.setString(4, vehicleStatus);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                            rs.getString("VEHICLE_ID"),
                            rs.getString("REGION_ID"),
                            rs.getString("REGION_NAME"),
                            rs.getString("VEHICLE_NUMBER"),
                            rs.getString("VEHICLE_TYPE"),
                            rs.getString("MANUFACTURER"),
                            rs.getInt("MODEL_YEAR"),
                            rs.getString("FUEL_TYPE"),
                            rs.getInt("SEAT_CAPACITY"),
                            rs.getBigDecimal("HOURLY_RATE"),
                            convertStatus(
                                    rs.getString("VEHICLE_STATUS"))
                    });
                }
            }

            resultLabel.setText(
                    "총 " + tableModel.getRowCount() + "대의 차량");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "차량 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 차량 상태 한글 변환
    private String convertStatus(String status) {

        return switch (status) {

            case "AVAILABLE" -> "이용 가능";

            case "MAINTENANCE" -> "정비 중";

            default -> status;
        };
    }

    // 차량 등록 및 수정 입력 화면
    private void showVehicleForm(boolean editMode) {

        int row = -1;

        if (editMode) {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(
                        this, "수정할 차량을 선택해주세요.");

                return;
            }

            row = table.convertRowIndexToModel(selectedRow);
        }

        JTextField idField = new JTextField(15);

        JComboBox<String> formRegionBox = new JComboBox<>();

        loadRegions(formRegionBox);

        JTextField numberField = new JTextField(15);

        JComboBox<String> typeBox = new JComboBox<>(
                new String[]{
                        "경차", "준중형", "중형", "SUV", "승합차"
                });

        JTextField manufacturerField = new JTextField(15);
        JTextField yearField = new JTextField(15);

        JComboBox<String> fuelBox = new JComboBox<>(
                new String[]{
                        "가솔린", "디젤", "전기", "하이브리드"
                });

        JTextField seatField = new JTextField(15);
        JTextField rateField = new JTextField(15);

        // 수정 시 기존 차량 정보 표시
        if (editMode) {

            idField.setText(
                    tableModel.getValueAt(row, 0).toString());

            idField.setEditable(false);

            String regionId =
                    tableModel.getValueAt(row, 1).toString();

            for (int i = 0;
                 i < formRegionBox.getItemCount(); i++) {

                if (formRegionBox.getItemAt(i)
                        .startsWith(regionId + " - ")) {

                    formRegionBox.setSelectedIndex(i);
                    break;
                }
            }

            numberField.setText(
                    tableModel.getValueAt(row, 3).toString());

            typeBox.setSelectedItem(
                    tableModel.getValueAt(row, 4));

            manufacturerField.setText(
                    tableModel.getValueAt(row, 5).toString());

            yearField.setText(
                    tableModel.getValueAt(row, 6).toString());

            fuelBox.setSelectedItem(
                    tableModel.getValueAt(row, 7));

            seatField.setText(
                    tableModel.getValueAt(row, 8).toString());

            rateField.setText(
                    tableModel.getValueAt(row, 9).toString());
        }

        JPanel formPanel = new JPanel(
                new GridLayout(9, 2, 10, 10));

        formPanel.add(new JLabel("차량 ID"));
        formPanel.add(idField);

        formPanel.add(new JLabel("지역"));
        formPanel.add(formRegionBox);

        formPanel.add(new JLabel("차량 번호"));
        formPanel.add(numberField);

        formPanel.add(new JLabel("차량 종류"));
        formPanel.add(typeBox);

        formPanel.add(new JLabel("제조사"));
        formPanel.add(manufacturerField);

        formPanel.add(new JLabel("연식"));
        formPanel.add(yearField);

        formPanel.add(new JLabel("연료 종류"));
        formPanel.add(fuelBox);

        formPanel.add(new JLabel("좌석 수"));
        formPanel.add(seatField);

        formPanel.add(new JLabel("시간당 요금"));
        formPanel.add(rateField);

        int result = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                editMode ? "차량 정보 수정" : "신규 차량 등록",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String vehicleId = idField.getText().trim();

        String region =
                (String) formRegionBox.getSelectedItem();

        String vehicleNumber = numberField.getText().trim();

        String vehicleType =
                (String) typeBox.getSelectedItem();

        String manufacturer =
                manufacturerField.getText().trim();

        String fuelType =
                (String) fuelBox.getSelectedItem();

        // 필수 입력값 확인
        if (vehicleId.isEmpty()
                || region == null
                || vehicleNumber.isEmpty()
                || manufacturer.isEmpty()
                || yearField.getText().trim().isEmpty()
                || seatField.getText().trim().isEmpty()
                || rateField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "모든 항목을 입력해주세요.");

            return;
        }

        if (vehicleId.length() > 30
                || vehicleNumber.length() > 20
                || manufacturer.length() > 30) {

            JOptionPane.showMessageDialog(
                    this, "입력 가능한 글자 수를 초과했습니다.");

            return;
        }

        String regionId = region.split(" - ", 2)[0];

        int year;
        int seats;
        BigDecimal rate;

        // 숫자 입력값 확인
        try {

            year = Integer.parseInt(
                    yearField.getText().trim());

            seats = Integer.parseInt(
                    seatField.getText().trim());

            rate = new BigDecimal(
                    rateField.getText().trim());

            if (year < 1900 || year > 2100
                    || seats < 1 || seats > 99
                    || rate.signum() < 0
                    || rate.scale() > 2
                    || rate.compareTo(
                    new BigDecimal("99999999.99")) > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "연식, 좌석 수 또는 요금의 범위를 확인해주세요.");

                return;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "연식, 좌석 수, 요금은 숫자로 입력해주세요.");

            return;
        }

        saveVehicle(
                editMode,
                vehicleId,
                regionId,
                vehicleNumber,
                vehicleType,
                manufacturer,
                year,
                fuelType,
                seats,
                rate);
    }

    // 차량 정보 저장
    private void saveVehicle(
            boolean editMode,
            String vehicleId,
            String regionId,
            String vehicleNumber,
            String vehicleType,
            String manufacturer,
            int year,
            String fuelType,
            int seats,
            BigDecimal rate) {

        String sql;

        if (editMode) {

            sql = """
                    UPDATE VEHICLES
                    SET REGION_ID = ?,
                        VEHICLE_NUMBER = ?,
                        VEHICLE_TYPE = ?,
                        MANUFACTURER = ?,
                        MODEL_YEAR = ?,
                        FUEL_TYPE = ?,
                        SEAT_CAPACITY = ?,
                        HOURLY_RATE = ?
                    WHERE VEHICLE_ID = ?
                    """;

        } else {

            sql = """
                    INSERT INTO VEHICLES (
                        REGION_ID,
                        VEHICLE_NUMBER,
                        VEHICLE_TYPE,
                        MANUFACTURER,
                        MODEL_YEAR,
                        FUEL_TYPE,
                        SEAT_CAPACITY,
                        HOURLY_RATE,
                        VEHICLE_ID,
                        VEHICLE_STATUS
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?,
                            'AVAILABLE')
                    """;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, regionId);
            pstmt.setString(2, vehicleNumber);
            pstmt.setString(3, vehicleType);
            pstmt.setString(4, manufacturer);
            pstmt.setInt(5, year);
            pstmt.setString(6, fuelType);
            pstmt.setInt(7, seats);
            pstmt.setBigDecimal(8, rate);
            pstmt.setString(9, vehicleId);

            int result = pstmt.executeUpdate();

            if (result == 1) {

                JOptionPane.showMessageDialog(
                        this,
                        editMode
                                ? "차량 정보가 수정되었습니다."
                                : "신규 차량이 등록되었습니다.");

                regionBox.setSelectedIndex(0);
                statusBox.setSelectedIndex(0);

                loadVehicles();

            } else {

                JOptionPane.showMessageDialog(
                        this, "차량 정보 저장에 실패했습니다.");
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1) {

                JOptionPane.showMessageDialog(
                        this,
                        "이미 등록된 차량 ID 또는 차량 번호입니다.");

            } else {

                JOptionPane.showMessageDialog(
                        this, "차량 정보 저장 중 오류가 발생했습니다.");
            }

            e.printStackTrace();
        }
    }

    // 차량 삭제
    private void deleteVehicle() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this, "삭제할 차량을 선택해주세요.");

            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        String vehicleId =
                tableModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "차량 ID: " + vehicleId
                        + "\n선택한 차량을 삭제하시겠습니까?",
                "차량 삭제 확인",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // 관련 기록이 없는 차량만 삭제
        String sql = """
                DELETE FROM VEHICLES V
                WHERE V.VEHICLE_ID = ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM RESERVATIONS R
                      WHERE R.VEHICLE_ID = V.VEHICLE_ID
                  )
                  AND NOT EXISTS (
                      SELECT 1
                      FROM MAINTENANCE_RECORDS M
                      WHERE M.VEHICLE_ID = V.VEHICLE_ID
                  )
                  AND NOT EXISTS (
                      SELECT 1
                      FROM VEHICLE_STATUS_HISTORY H
                      WHERE H.VEHICLE_ID = V.VEHICLE_ID
                  )
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicleId);

            int result = pstmt.executeUpdate();

            if (result == 1) {

                JOptionPane.showMessageDialog(
                        this, "차량이 삭제되었습니다.");

                loadVehicles();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "예약, 정비 또는 상태 변경 기록이 존재하여"
                                + " 삭제할 수 없거나 차량이 존재하지 않습니다.");
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 2292) {

                JOptionPane.showMessageDialog(
                        this,
                        "관련 데이터가 존재하여 삭제할 수 없습니다.");

            } else {

                JOptionPane.showMessageDialog(
                        this, "차량 삭제 중 오류가 발생했습니다.");
            }

            e.printStackTrace();
        }
    }
}