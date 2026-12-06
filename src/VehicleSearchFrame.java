import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import javax.swing.table.DefaultTableCellRenderer;
import java.text.DecimalFormat;

public class VehicleSearchFrame extends JPanel {

    private JComboBox<String> regionBox;
    private JComboBox<String> typeBox;
    private JComboBox<String> manufacturerBox;
    private JComboBox<String> fuelBox;

    private JTextField seatField;
    private JTextField rateField;
    private JTextField startField;
    private JTextField endField;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;
    // 마지막으로 검색한 예약 시간 저장
    private String searchedStartTime;
    private String searchedEndTime;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color gray = new Color(100, 116, 139);

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private String memberId;


    public VehicleSearchFrame(String memberId) {

        this.memberId = memberId;

        setLayout(new BorderLayout(0, 20));
        setBackground(background);

        // 상단 제목 영역
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 6));
        header.setOpaque(false);

        JLabel title = new JLabel("차량 검색");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 30));
        title.setForeground(navy);

        JLabel subtitle = new JLabel(
                "원하는 조건에 맞는 차량을 검색하세요.");
        subtitle.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        subtitle.setForeground(gray);

        header.add(title);
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // 검색 조건 카드
        JPanel searchCard = new JPanel(new BorderLayout(0, 18));
        searchCard.setBackground(Color.WHITE);
        searchCard.setBorder(createCardBorder());

        JLabel searchTitle = new JLabel("차량 검색 조건");
        searchTitle.setFont(new Font("맑은 고딕", Font.BOLD, 19));
        searchTitle.setForeground(navy);

        searchCard.add(searchTitle, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(
                new GridLayout(2, 4, 18, 18));
        searchPanel.setOpaque(false);

        regionBox = new JComboBox<>(new String[]{
                "전체", "부산", "울산", "경남"
        });

        typeBox = new JComboBox<>(new String[]{
                "전체", "경차", "준중형", "중형", "SUV", "승합차"
        });

        manufacturerBox = new JComboBox<>(new String[]{
                "전체", "현대", "기아", "쉐보레", "제네시스"
        });

        fuelBox = new JComboBox<>(new String[]{
                "전체", "가솔린", "디젤", "하이브리드", "전기"
        });

        seatField = new JTextField();
        rateField = new JTextField();
        startField = new JTextField();
        endField = new JTextField();

        setDefaultTime();

        addField(searchPanel, "지역", regionBox);
        addField(searchPanel, "차량 종류", typeBox);
        addField(searchPanel, "제조사", manufacturerBox);
        addField(searchPanel, "연료 종류", fuelBox);
        addField(searchPanel, "최소 좌석 수", seatField);
        addField(searchPanel, "최대 시간당 요금 (원)", rateField);
        addField(searchPanel, "시작 일시", startField);
        addField(searchPanel, "종료 일시", endField);

        searchCard.add(searchPanel, BorderLayout.CENTER);

        // 검색 및 초기화 버튼
        JPanel searchButtons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchButtons.setOpaque(false);

        JButton resetButton = createButton("초기화", false);
        JButton searchButton = createButton("차량 검색", true);

        searchButtons.add(resetButton);
        searchButtons.add(searchButton);

        searchCard.add(searchButtons, BorderLayout.SOUTH);

        // 검색 결과 카드
        JPanel resultCard = new JPanel(new BorderLayout(0, 15));
        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(createCardBorder());

        JPanel resultHeader = new JPanel(new BorderLayout());
        resultHeader.setOpaque(false);

        JLabel resultTitle = new JLabel("검색 차량 목록");
        resultTitle.setFont(new Font("맑은 고딕", Font.BOLD, 19));
        resultTitle.setForeground(navy);

        resultLabel = new JLabel("검색 결과: 0건");
        resultLabel.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        resultLabel.setForeground(gray);

        resultHeader.add(resultTitle, BorderLayout.WEST);
        resultHeader.add(resultLabel, BorderLayout.EAST);

        resultCard.add(resultHeader, BorderLayout.NORTH);

        // 검색 결과 테이블
        tableModel = new DefaultTableModel(
                new String[]{
                        "차량 ID", "차량 번호", "지역", "차량 종류",
                        "제조사", "연식", "연료 종류", "좌석 수",
                        "시간당 요금", "차량 상태"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        table.setRowHeight(38);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.setAutoCreateRowSorter(true);

        table.setBackground(Color.WHITE);
        table.setForeground(navy);

        table.setSelectionBackground(
                new Color(224, 231, 255));
        table.setSelectionForeground(navy);

        table.setGridColor(new Color(226, 232, 240));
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
                new Dimension(0, 40));

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)));

        scrollPane.getViewport().setBackground(Color.WHITE);

        resultCard.add(scrollPane, BorderLayout.CENTER);

        // 하단 예약 버튼 영역
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        JLabel guide = new JLabel(
                "예약할 차량을 목록에서 선택해주세요.");

        guide.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        guide.setForeground(gray);

        JButton reserveButton =
                createButton("선택 차량 예약", true);

        reserveButton.setPreferredSize(
                new Dimension(170, 42));

        bottom.add(guide, BorderLayout.WEST);
        bottom.add(reserveButton, BorderLayout.EAST);

        resultCard.add(bottom, BorderLayout.SOUTH);

        // 중앙 화면 구성
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);

        center.add(searchCard, BorderLayout.NORTH);
        center.add(resultCard, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // 기존 기능 이벤트 연결
        searchButton.addActionListener(e -> searchVehicles());
        resetButton.addActionListener(e -> resetFields());
        reserveButton.addActionListener(e -> reserveSelectedVehicle());
    }

    // 카드 테두리 디자인
    private javax.swing.border.Border createCardBorder() {

        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(
                        20, 22, 20, 22));
    }

    // 검색 조건 입력창 배치
    private void addField(JPanel panel, String label,
                          JComponent component) {

        JPanel fieldPanel = new JPanel(
                new BorderLayout(0, 8));

        fieldPanel.setOpaque(false);

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        fieldLabel.setForeground(navy);

        component.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        component.setPreferredSize(
                new Dimension(0, 40));

        component.setBackground(
                new Color(248, 250, 252));

        component.setForeground(navy);

        if (component instanceof JTextField) {

            component.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(203, 213, 225)),
                            BorderFactory.createEmptyBorder(
                                    0, 10, 0, 10)));
        }

        fieldPanel.add(fieldLabel, BorderLayout.NORTH);
        fieldPanel.add(component, BorderLayout.CENTER);

        panel.add(fieldPanel);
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


    // 기본 이용 시간 설정
    private void setDefaultTime() {

        LocalDateTime start = LocalDateTime.now()
                .plusDays(1)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        startField.setText(start.format(formatter));
        endField.setText(start.plusHours(3).format(formatter));
    }

    // 지역 이름을 지역 ID로 변환
    private String getRegionId() {

        String region = (String) regionBox.getSelectedItem();

        return switch (region) {
            case "부산" -> "R001";
            case "울산" -> "R002";
            case "경남" -> "R003";
            default -> null;
        };
    }

    // 전체 선택 시 NULL 반환
    private String getSelectedValue(JComboBox<String> box) {

        String value = (String) box.getSelectedItem();

        return "전체".equals(value) ? null : value;
    }

    // 차량 검색 프로시저 호출
    private void searchVehicles() {
        // 기존 검색 시간 및 검색 결과 초기화
        searchedStartTime = null;
        searchedEndTime = null;
        tableModel.setRowCount(0);
        try {

            String regionId = getRegionId();
            String vehicleType = getSelectedValue(typeBox);
            String manufacturer = getSelectedValue(manufacturerBox);
            String fuelType = getSelectedValue(fuelBox);

            String seat = seatField.getText().trim();
            String rate = rateField.getText().trim();

            Integer seatCapacity = seat.isEmpty()
                    ? null : Integer.parseInt(seat);

            Integer maxRate = rate.isEmpty()
                    ? null : Integer.parseInt(rate);

            if ((seatCapacity != null && seatCapacity <= 0)
                    || (maxRate != null && maxRate <= 0)) {

                JOptionPane.showMessageDialog(
                        this, "좌석 수와 요금은 양수를 입력해주세요.");
                return;
            }

            // 이용 시작 및 종료 시간 변환
            LocalDateTime start = LocalDateTime.parse(
                    startField.getText().trim(), formatter);

            LocalDateTime end = LocalDateTime.parse(
                    endField.getText().trim(), formatter);

            if (!end.isAfter(start)) {
                JOptionPane.showMessageDialog(
                        this, "종료 시간은 시작 시간보다 늦어야 합니다.");
                return;
            }

            // 저장 프로시저 호출 SQL
            String sql =
                    "{call SP_SEARCH_VEHICLES(?,?,?,?,?,?,?,?,?,?)}";

            try (Connection conn = DBConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall(sql)) {

                // IN 매개변수 설정
                cstmt.setString(1, regionId);
                cstmt.setString(2, vehicleType);
                cstmt.setString(3, manufacturer);
                cstmt.setString(4, fuelType);

                if (seatCapacity == null) {
                    cstmt.setNull(5, Types.NUMERIC);
                } else {
                    cstmt.setInt(5, seatCapacity);
                }

                if (maxRate == null) {
                    cstmt.setNull(6, Types.NUMERIC);
                } else {
                    cstmt.setInt(6, maxRate);
                }

                cstmt.setTimestamp(7, Timestamp.valueOf(start));
                cstmt.setTimestamp(8, Timestamp.valueOf(end));

                cstmt.setString(9, "RATE");

                // OUT 매개변수 설정
                cstmt.registerOutParameter(
                        10, oracle.jdbc.OracleTypes.CURSOR);

                // 프로시저 실행
                cstmt.execute();

                // 검색 결과 조회
                try (ResultSet rs =
                             (ResultSet) cstmt.getObject(10)) {

                    ResultSetMetaData meta = rs.getMetaData();
                    int columnCount = meta.getColumnCount();

                    tableModel.setRowCount(0);
                    tableModel.setColumnCount(0);

                    // 조회 결과의 컬럼명 가져오기
                    for (int i = 1; i <= columnCount; i++) {

                        String columnName = meta.getColumnLabel(i);

                        String koreanName = switch (columnName) {
                            case "VEHICLE_ID" -> "차량 ID";
                            case "VEHICLE_NUMBER" -> "차량 번호";
                            case "REGION_NAME" -> "지역";
                            case "VEHICLE_TYPE" -> "차량 종류";
                            case "MANUFACTURER" -> "제조사";
                            case "MODEL_YEAR" -> "연식";
                            case "FUEL_TYPE" -> "연료 종류";
                            case "SEAT_CAPACITY" -> "좌석 수";
                            case "HOURLY_RATE" -> "시간당 요금";
                            case "VEHICLE_STATUS" -> "차량 상태";
                            default -> columnName;
                        };

                        tableModel.addColumn(koreanName);
                    }

                    // 조회 결과를 JTable에 추가
                    while (rs.next()) {

                        Object[] row = new Object[columnCount];

                        for (int i = 0; i < columnCount; i++) {
                            row[i] = rs.getObject(i + 1);
                        }

                        tableModel.addRow(row);
                    }
                    // 테이블 내용 가운데 정렬
                    DefaultTableCellRenderer centerRenderer =
                            new DefaultTableCellRenderer();

                    centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

// 금액 표시 형식 설정
                    DefaultTableCellRenderer moneyRenderer =
                            new DefaultTableCellRenderer() {

                                private final DecimalFormat format =
                                        new DecimalFormat("#,##0.##");

                                @Override
                                protected void setValue(Object value) {
                                    setText(value instanceof Number
                                            ? format.format(value) + "원"
                                            : "");
                                }
                            };

                    moneyRenderer.setHorizontalAlignment(SwingConstants.CENTER);

// 각 테이블 열에 표시 형식 적용
                    for (int i = 0; i < table.getColumnCount(); i++) {

                        if ("시간당 요금".equals(table.getColumnName(i))) {
                            table.getColumnModel().getColumn(i)
                                    .setCellRenderer(moneyRenderer);
                        } else {
                            table.getColumnModel().getColumn(i)
                                    .setCellRenderer(centerRenderer);
                        }
                    }
                    resultLabel.setText(
                            "검색 결과: "
                                    + tableModel.getRowCount() + "건");
                }
            }

// 정상적으로 검색한 예약 시간 저장
            searchedStartTime = startField.getText().trim();
            searchedEndTime = endField.getText().trim();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "좌석 수와 요금은 숫자로 입력해주세요.");

        } catch (java.time.format.DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this, "날짜 형식: yyyy-MM-dd HH:mm");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "차량 검색 중 오류가 발생했습니다.");
            e.printStackTrace();
        }
    }
    // 선택한 차량 예약
    private void reserveSelectedVehicle() {
        // 검색 이후 예약 시간이 변경되었는지 확인
        if (searchedStartTime == null
                || searchedEndTime == null
                || !startField.getText().trim().equals(searchedStartTime)
                || !endField.getText().trim().equals(searchedEndTime)) {

            JOptionPane.showMessageDialog(
                    this,
                    "예약 시간이 변경되었거나 검색하지 않았습니다."
                            + "\n차량을 다시 검색해주세요.");

            return;
        }

        int selectedRow = table.getSelectedRow();

        // 차량 선택 여부 확인
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "예약할 차량을 선택해주세요.");
            return;
        }

        // 선택한 차량 ID 가져오기
        int modelRow = table.convertRowIndexToModel(selectedRow);

        String vehicleId =
                tableModel.getValueAt(modelRow, 0).toString();

        // 예약 처리 클래스 호출
        boolean success = ReservationService.reserveVehicle(
                this,
                memberId,
                vehicleId,
                startField.getText().trim(),
                endField.getText().trim()
        );

        // 예약 성공 시 검색 결과 갱신
        if (success) {
            searchVehicles();
        }
    }
    // 검색 조건 초기화
    private void resetFields() {

        regionBox.setSelectedIndex(0);
        typeBox.setSelectedIndex(0);
        manufacturerBox.setSelectedIndex(0);
        fuelBox.setSelectedIndex(0);

        seatField.setText("");
        rateField.setText("");

        setDefaultTime();

        // 저장된 검색 시간 초기화
        searchedStartTime = null;
        searchedEndTime = null;

        tableModel.setRowCount(0);
        resultLabel.setText("검색 결과: 0건");
    }
}