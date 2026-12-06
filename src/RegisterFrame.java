import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterFrame extends JFrame {

    private JTextField idField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField licenseField;


    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color gray = new Color(100, 116, 139);
    private final Color background = new Color(241, 245, 249);


    public RegisterFrame() {

        setTitle("Smart Car Sharing - 회원가입");
        setSize(950, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        // 전체 화면 구성
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(background);
        setContentPane(panel);

        // 상단 브랜드 영역
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);

        header.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 30, 12, 30));

        JPanel brandPanel = new JPanel(
                new GridLayout(2, 1));

        brandPanel.setOpaque(false);

        JLabel brand = new JLabel("SMART CAR SHARING");

        brand.setFont(
                new Font("맑은 고딕", Font.BOLD, 24));

        brand.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "스마트 차량 공유 및 추천 시스템");

        subtitle.setFont(
                new Font("맑은 고딕", Font.PLAIN, 12));

        subtitle.setForeground(
                new Color(203, 213, 225));

        brandPanel.add(brand);
        brandPanel.add(subtitle);

        header.add(brandPanel, BorderLayout.WEST);

        panel.add(header, BorderLayout.NORTH);

        // 중앙 회원가입 영역
        JPanel center = new JPanel(new BorderLayout(15, 15));

        center.setBackground(background);

        center.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 30, 20, 30));

        // 화면 제목
        JPanel titlePanel = new JPanel(
                new GridLayout(2, 1, 0, 5));

        titlePanel.setOpaque(false);

        JLabel title = new JLabel("회원가입");

        title.setFont(
                new Font("맑은 고딕", Font.BOLD, 28));

        title.setForeground(navy);

        JLabel guide = new JLabel(
                "차량 공유 서비스 이용을 위한 회원 정보를 입력해주세요.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        guide.setForeground(gray);

        titlePanel.add(title);
        titlePanel.add(guide);

        center.add(titlePanel, BorderLayout.NORTH);

        // 회원 정보 입력 카드
        JPanel card = new JPanel(new BorderLayout(15, 15));

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(219, 226, 236)),
                        BorderFactory.createEmptyBorder(
                                20, 25, 20, 25)));

        // 카드 제목
        JPanel cardHeader = new JPanel(new BorderLayout());

        cardHeader.setOpaque(false);

        JLabel cardTitle = new JLabel("회원 기본 정보");

        cardTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 18));

        cardTitle.setForeground(navy);

        JLabel requiredLabel = new JLabel("* 필수 입력 항목");

        requiredLabel.setFont(
                new Font("맑은 고딕", Font.PLAIN, 12));

        requiredLabel.setForeground(
                new Color(220, 38, 38));

        cardHeader.add(cardTitle, BorderLayout.WEST);
        cardHeader.add(requiredLabel, BorderLayout.EAST);

        card.add(cardHeader, BorderLayout.NORTH);

        // 회원 정보 입력창 생성
        idField = new JTextField();
        passwordField = new JPasswordField();
        confirmField = new JPasswordField();
        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        licenseField = new JTextField();

        // 입력창 2열 배치
        JPanel formPanel = new JPanel(
                new GridLayout(4, 2, 20, 12));

        formPanel.setOpaque(false);

        addField(formPanel, "아이디 *", idField);
        addField(formPanel, "이름 *", nameField);

        addField(formPanel, "비밀번호 *", passwordField);
        addField(formPanel, "비밀번호 확인 *", confirmField);

        addField(formPanel, "전화번호 *", phoneField);
        addField(formPanel, "이메일 *", emailField);

        addField(formPanel, "운전면허번호 *", licenseField);

        // 회원 유형 표시
        JTextField memberTypeField = new JTextField("일반 회원");

        addField(formPanel, "회원 유형", memberTypeField);

        memberTypeField.setEditable(false);

        memberTypeField.setBackground(
                new Color(226, 232, 240));

        memberTypeField.setForeground(gray);

        card.add(formPanel, BorderLayout.CENTER);

        // 하단 버튼 영역
        JPanel bottom = new JPanel(new BorderLayout());

        bottom.setOpaque(false);

        JLabel notice = new JLabel(
                "차량 이용을 위해 운전면허번호를 반드시 입력해주세요.");

        notice.setFont(
                new Font("맑은 고딕", Font.PLAIN, 12));

        notice.setForeground(gray);

        JButton cancelButton = createButton(
                "취소",
                new Color(226, 232, 240),
                navy);

        JButton registerButton = createButton(
                "가입하기", blue, Color.WHITE);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttonPanel.setOpaque(false);

        buttonPanel.add(cancelButton);
        buttonPanel.add(registerButton);

        bottom.add(notice, BorderLayout.WEST);
        bottom.add(buttonPanel, BorderLayout.EAST);

        card.add(bottom, BorderLayout.SOUTH);

        center.add(card, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);

        // 하단 서비스 이름
        JLabel footer = new JLabel(
                "SMART CAR SHARING",
                SwingConstants.CENTER);

        footer.setFont(
                new Font("맑은 고딕", Font.PLAIN, 11));

        footer.setForeground(gray);

        footer.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 0, 12, 0));

        panel.add(footer, BorderLayout.SOUTH);

        // 기존 버튼 이벤트
        registerButton.addActionListener(e -> register());

        cancelButton.addActionListener(e -> dispose());

        // Enter 키로 회원가입
        getRootPane().setDefaultButton(registerButton);
    }

    // 공통 입력창 디자인
    private void addField(JPanel panel, String label,
                          JTextField field) {

        JPanel fieldPanel = new JPanel(
                new BorderLayout(0, 7));

        fieldPanel.setOpaque(false);

        JLabel textLabel = new JLabel(label);

        textLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));

        textLabel.setForeground(navy);

        field.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        field.setBackground(
                new Color(248, 250, 252));

        field.setForeground(navy);
        field.setCaretColor(navy);

        field.setPreferredSize(new Dimension(300, 42));
        field.setMinimumSize(new Dimension(100, 42));

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(203, 213, 225)),
                        BorderFactory.createEmptyBorder(
                                0, 12, 0, 12)));

        fieldPanel.add(textLabel, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.SOUTH);

        panel.add(fieldPanel);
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


    // 회원가입 처리 메소드
    private void register() {

        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String license = licenseField.getText().trim();
        // 운전면허번호 필수 입력 확인
        if (license.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "운전면허번호를 입력해주세요.");
            return;
        }

        // 필수 입력값 확인
        if (id.isEmpty() || password.isEmpty()
                || confirm.isEmpty() || name.isEmpty()
                || phone.isEmpty() || email.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "필수 항목을 모두 입력해주세요.");
            return;
        }

        // 비밀번호 일치 여부 확인
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(
                    this, "비밀번호가 일치하지 않습니다.");
            return;
        }

        // 입력값 길이 확인
        if (id.length() > 30 || name.length() > 50
                || phone.length() > 20 || email.length() > 100
                || license.length() > 50) {

            JOptionPane.showMessageDialog(
                    this, "입력 가능한 글자 수를 초과했습니다.");
            return;
        }

        // 회원 정보 삽입 SQL
        String sql = """
                INSERT INTO MEMBERS (
                    MEMBER_ID, PASSWORD_HASH, NAME,
                    PHONE, EMAIL, LICENSE_NUMBER,
                    JOIN_DATE, MEMBER_TYPE
                )
                VALUES (
                    ?,
                    RAWTOHEX(STANDARD_HASH(?, 'SHA256')),
                    ?, ?, ?, ?, SYSDATE, 'USER'
                )
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.setString(2, password);
            pstmt.setString(3, name);
            pstmt.setString(4, phone);
            pstmt.setString(5, email);

            if (license.isEmpty()) {
                pstmt.setNull(6, Types.VARCHAR);
            } else {
                pstmt.setString(6, license);
            }

            int result = pstmt.executeUpdate();

            if (result > 0) {
                JOptionPane.showMessageDialog(
                        this, "회원가입이 완료되었습니다.");
                dispose();
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1) {
                JOptionPane.showMessageDialog(
                        this, "이미 등록된 회원 정보가 있습니다.");
            } else {
                JOptionPane.showMessageDialog(
                        this, "회원가입 중 오류가 발생했습니다.");
                e.printStackTrace();
            }
        }
    }
}