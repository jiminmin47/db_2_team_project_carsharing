import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField idField;
    private JPasswordField passwordField;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color gray = new Color(100, 116, 139);
    private final Color background = new Color(241, 245, 249);


    public LoginFrame() {

        setTitle("Smart Car Sharing - 로그인");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 전체 화면 구성
        JPanel panel = new JPanel(
                new GridLayout(1, 2));

        panel.setBackground(Color.WHITE);

        setContentPane(panel);

        // 왼쪽 서비스 소개 영역
        JPanel leftPanel = new JPanel(
                new GridBagLayout());

        leftPanel.setBackground(navy);

        JPanel introPanel = new JPanel();

        introPanel.setLayout(
                new BoxLayout(introPanel, BoxLayout.Y_AXIS));

        introPanel.setOpaque(false);

        introPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 40, 30, 40));

        JLabel brandLabel = new JLabel("SMART CAR");

        brandLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 38));

        brandLabel.setForeground(Color.WHITE);
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandLabel2 = new JLabel("SHARING");

        brandLabel2.setFont(
                new Font("맑은 고딕", Font.BOLD, 38));

        brandLabel2.setForeground(
                new Color(165, 180, 252));

        brandLabel2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "스마트 차량 공유 및 추천 시스템");

        subtitle.setFont(
                new Font("맑은 고딕", Font.PLAIN, 16));

        subtitle.setForeground(
                new Color(203, 213, 225));

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        introPanel.add(brandLabel);
        introPanel.add(brandLabel2);

        introPanel.add(Box.createVerticalStrut(18));
        introPanel.add(subtitle);

        introPanel.add(Box.createVerticalStrut(30));

        // 구분선
        JPanel line = new JPanel();

        line.setBackground(new Color(71, 85, 105));

        line.setPreferredSize(new Dimension(320, 1));
        line.setMinimumSize(new Dimension(0, 1));
        line.setMaximumSize(new Dimension(320, 1));

        line.setAlignmentX(Component.LEFT_ALIGNMENT);

        introPanel.add(line);

        introPanel.add(Box.createVerticalStrut(30));

        // 서비스 주요 기능 소개
        addFeature(introPanel, "조건별 차량 검색 및 추천");

        introPanel.add(Box.createVerticalStrut(20));

        addFeature(introPanel, "간편한 차량 예약 및 대여");

        introPanel.add(Box.createVerticalStrut(20));

        addFeature(introPanel, "체계적인 차량 정비 관리");

        introPanel.add(Box.createVerticalStrut(45));

        JLabel systemLabel = new JLabel(
                "SMART CAR SHARING SYSTEM");

        systemLabel.setFont(
                new Font("맑은 고딕", Font.PLAIN, 11));

        systemLabel.setForeground(
                new Color(148, 163, 184));

        systemLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        introPanel.add(systemLabel);

        leftPanel.add(introPanel);

        // 오른쪽 로그인 영역
        JPanel rightPanel = new JPanel(
                new GridBagLayout());

        rightPanel.setBackground(Color.WHITE);

        JPanel loginPanel = new JPanel();

        loginPanel.setLayout(
                new BoxLayout(loginPanel, BoxLayout.Y_AXIS));

        loginPanel.setOpaque(false);

        loginPanel.setPreferredSize(
                new Dimension(340, 440));

        // 로그인 제목
        JLabel title = new JLabel("로그인");

        title.setFont(
                new Font("맑은 고딕", Font.BOLD, 32));

        title.setForeground(navy);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel guide = new JLabel(
                "서비스 이용을 위해 로그인해주세요.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        guide.setForeground(gray);
        guide.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginPanel.add(title);

        loginPanel.add(Box.createVerticalStrut(8));

        loginPanel.add(guide);

        loginPanel.add(Box.createVerticalStrut(35));

        // 아이디 입력
        idField = new JTextField();

        addInputField(loginPanel, "아이디", idField);

        loginPanel.add(Box.createVerticalStrut(20));

        // 비밀번호 입력
        passwordField = new JPasswordField();

        addInputField(
                loginPanel, "비밀번호", passwordField);

        loginPanel.add(Box.createVerticalStrut(30));

        // 로그인 버튼
        JButton loginButton =
                createButton("로그인", blue, Color.WHITE);

        loginPanel.add(loginButton);

        loginPanel.add(Box.createVerticalStrut(12));

        // 회원가입 버튼
        JButton registerButton =
                createButton(
                        "회원가입",
                        new Color(226, 232, 240),
                        navy);

        loginPanel.add(registerButton);

        loginPanel.add(Box.createVerticalStrut(25));

        JLabel footer = new JLabel(
                "SMART CAR SHARING",
                SwingConstants.CENTER);

        footer.setFont(
                new Font("맑은 고딕", Font.PLAIN, 11));

        footer.setForeground(gray);

        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        footer.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 25));

        loginPanel.add(footer);

        rightPanel.add(loginPanel);

        // 전체 화면에 좌우 영역 추가
        panel.add(leftPanel);
        panel.add(rightPanel);

        // 기존 버튼 이벤트 연결
        loginButton.addActionListener(e -> login());

        registerButton.addActionListener(e ->
                new RegisterFrame().setVisible(true));

        // Enter 키로 로그인
        getRootPane().setDefaultButton(loginButton);
    }

    // 서비스 소개 문구 디자인
    private void addFeature(JPanel panel, String text) {

        JPanel featurePanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        featurePanel.setOpaque(false);

        featurePanel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel checkLabel = new JLabel("●");

        checkLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        checkLabel.setForeground(
                new Color(165, 180, 252));

        JLabel textLabel = new JLabel(text);

        textLabel.setFont(
                new Font("맑은 고딕", Font.PLAIN, 15));

        textLabel.setForeground(
                new Color(226, 232, 240));

        featurePanel.add(checkLabel);
        featurePanel.add(textLabel);

        featurePanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 25));

        panel.add(featurePanel);
    }

    // 공통 입력란 디자인
    private void addInputField(
            JPanel panel, String label,
            JTextField field) {

        JLabel textLabel = new JLabel(label);

        textLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        textLabel.setForeground(navy);

        textLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        field.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        field.setBackground(
                new Color(248, 250, 252));

        field.setForeground(navy);

        field.setCaretColor(navy);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(203, 213, 225)),
                        BorderFactory.createEmptyBorder(
                                0, 12, 0, 12)));

        field.setPreferredSize(
                new Dimension(340, 45));

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45));

        field.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        panel.add(textLabel);

        panel.add(Box.createVerticalStrut(8));

        panel.add(field);
    }

    // 공통 버튼 디자인
    private JButton createButton(
            String text, Color bg, Color fg) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("맑은 고딕", Font.BOLD, 15));

        button.setBackground(bg);
        button.setForeground(fg);

        button.setPreferredSize(
                new Dimension(340, 45));

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45));

        button.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }


    // 로그인 처리 메소드
    private void login() {

        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());

        // 입력값 검사
        if (id.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "아이디와 비밀번호를 입력해주세요.");
            return;
        }

        // 회원 정보 조회 SQL
        String sql = """
                SELECT MEMBER_ID, NAME, MEMBER_TYPE
                FROM MEMBERS
                WHERE MEMBER_ID = ?
                AND PASSWORD_HASH =
                    RAWTOHEX(STANDARD_HASH(?, 'SHA256'))
                """;

        // JDBC를 이용한 데이터베이스 조회
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    String name = rs.getString("NAME");
                    String memberType = rs.getString("MEMBER_TYPE");

                    // 로그인 성공 메시지
                    JOptionPane.showMessageDialog(
                            this, name + "님, 환영합니다!");

// 메인 화면 실행
                    new MainFrame(id, name, memberType).setVisible(true);

// 기존 로그인 화면 닫기
                    dispose();

                } else {
                    JOptionPane.showMessageDialog(
                            this, "아이디 또는 비밀번호가 일치하지 않습니다.");
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "데이터베이스 오류가 발생했습니다.");
            e.printStackTrace();
        }
    }

    // 로그인 화면 실행
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}