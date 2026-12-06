import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class MyInfoFrame extends JPanel {

    private String memberId;

    private JTextField idField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField licenseField;
    private JTextField joinDateField;
    private JTextField typeField;

    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color gray = new Color(100, 116, 139);


    public MyInfoFrame(String memberId) {

        this.memberId = memberId;

        setLayout(new BorderLayout(0, 20));
        setBackground(background);

        // 상단 제목 영역
        JPanel header = new JPanel(
                new GridLayout(2, 1, 0, 6));

        header.setOpaque(false);

        JLabel titleLabel = new JLabel("내 정보");

        titleLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 30));

        titleLabel.setForeground(navy);

        JLabel subLabel = new JLabel(
                "회원 정보를 확인하고 개인정보를 관리할 수 있습니다.");

        subLabel.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        subLabel.setForeground(gray);

        header.add(titleLabel);
        header.add(subLabel);

        add(header, BorderLayout.NORTH);

        // 회원 기본 정보 카드
        JPanel infoCard = new JPanel(
                new BorderLayout(0, 20));

        infoCard.setBackground(Color.WHITE);
        infoCard.setBorder(createCardBorder());

        JLabel infoTitle = new JLabel("회원 기본 정보");

        infoTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        infoTitle.setForeground(navy);

        infoCard.add(infoTitle, BorderLayout.NORTH);

        // 회원 정보 입력란 생성
        idField = new JTextField();
        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        licenseField = new JTextField();
        joinDateField = new JTextField();
        typeField = new JTextField();

        // 수정 불가능한 항목
        idField.setEditable(false);
        joinDateField.setEditable(false);
        typeField.setEditable(false);

        // 입력 영역 구성
        JPanel formPanel = new JPanel(
                new GridLayout(4, 2, 20, 15));

        formPanel.setOpaque(false);

        addField(formPanel, "회원 아이디", idField);
        addField(formPanel, "이름", nameField);
        addField(formPanel, "전화번호", phoneField);
        addField(formPanel, "이메일", emailField);
        addField(formPanel, "운전면허번호", licenseField);
        addField(formPanel, "가입일", joinDateField);
        addField(formPanel, "회원 유형", typeField);

        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);

        formPanel.add(emptyPanel);

        infoCard.add(formPanel, BorderLayout.CENTER);

        // 회원 정보 수정 버튼 영역
        JPanel infoBottom = new JPanel(new BorderLayout());

        infoBottom.setOpaque(false);

        JLabel guide = new JLabel(
                "회원 아이디, 가입일, 회원 유형은 변경할 수 없습니다.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        guide.setForeground(gray);

        JButton refreshButton =
                createButton("새로고침", false);

        JButton saveButton =
                createButton("정보 수정", true);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttonPanel.setOpaque(false);

        buttonPanel.add(refreshButton);
        buttonPanel.add(saveButton);

        infoBottom.add(guide, BorderLayout.WEST);
        infoBottom.add(buttonPanel, BorderLayout.EAST);

        infoCard.add(infoBottom, BorderLayout.SOUTH);

        // 보안 설정 카드
        JPanel securityCard = new JPanel(
                new BorderLayout(20, 10));

        securityCard.setBackground(Color.WHITE);
        securityCard.setBorder(createCardBorder());

        JPanel securityText = new JPanel(
                new GridLayout(2, 1, 0, 10));

        securityText.setOpaque(false);

        JLabel securityTitle = new JLabel("보안 설정");

        securityTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 19));

        securityTitle.setForeground(navy);

        JLabel securityGuide = new JLabel(
                "계정 보호를 위해 비밀번호를 변경할 수 있습니다.");

        securityGuide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 13));

        securityGuide.setForeground(gray);

        securityText.add(securityTitle);
        securityText.add(securityGuide);

        JButton passwordButton =
                createButton("비밀번호 변경", true);

        passwordButton.setPreferredSize(
                new Dimension(170, 42));

        JPanel passwordPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 8));

        passwordPanel.setOpaque(false);
        passwordPanel.add(passwordButton);

        securityCard.add(securityText, BorderLayout.CENTER);
        securityCard.add(passwordPanel, BorderLayout.EAST);

        // 중앙 화면 구성
        JPanel center = new JPanel(
                new BorderLayout(0, 20));

        center.setOpaque(false);

        center.add(infoCard, BorderLayout.CENTER);
        center.add(securityCard, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        // 기존 기능 이벤트 연결
        saveButton.addActionListener(
                e -> updateInfo());

        passwordButton.addActionListener(
                e -> changePassword());

        refreshButton.addActionListener(
                e -> loadInfo());

        // 화면 실행 시 회원 정보 조회
        loadInfo();
    }

    // 입력 항목 추가 및 디자인
    private void addField(JPanel panel,
                          String label,
                          JTextField field) {

        JPanel fieldPanel = new JPanel(
                new BorderLayout(0, 7));

        fieldPanel.setOpaque(false);

        JLabel textLabel = new JLabel(label);

        textLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));

        textLabel.setForeground(navy);

        field.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));

        field.setPreferredSize(
                new Dimension(200, 42));

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(203, 213, 225)),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12)));

        // 수정 가능 여부에 따른 입력란 색상 구분
        if (field.isEditable()) {

            field.setBackground(
                    new Color(248, 250, 252));

            field.setForeground(navy);

        } else {

            field.setBackground(
                    new Color(226, 232, 240));

            field.setForeground(gray);
        }

        fieldPanel.add(textLabel, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);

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


    // 회원 정보 조회
    private void loadInfo() {

        String sql = """
                SELECT MEMBER_ID,
                       NAME,
                       PHONE,
                       EMAIL,
                       LICENSE_NUMBER,
                       TO_CHAR(JOIN_DATE, 'YYYY-MM-DD') AS JOIN_DAY,
                       MEMBER_TYPE
                FROM MEMBERS
                WHERE MEMBER_ID = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, memberId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    idField.setText(rs.getString("MEMBER_ID"));
                    nameField.setText(rs.getString("NAME"));
                    phoneField.setText(rs.getString("PHONE"));
                    emailField.setText(rs.getString("EMAIL"));
                    licenseField.setText(
                            rs.getString("LICENSE_NUMBER"));

                    joinDateField.setText(
                            rs.getString("JOIN_DAY"));

                    String type = rs.getString("MEMBER_TYPE");

                    typeField.setText(
                            "ADMIN".equals(type)
                                    ? "관리자" : "일반 회원");

                } else {

                    JOptionPane.showMessageDialog(
                            this, "회원 정보를 찾을 수 없습니다.");

                    idField.setText("");
                    nameField.setText("");
                    phoneField.setText("");
                    emailField.setText("");
                    licenseField.setText("");
                    joinDateField.setText("");
                    typeField.setText("");

                    return;
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "회원 정보 조회 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }

    // 회원 정보 수정
    private void updateInfo() {

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String license = licenseField.getText().trim();

        // 필수 입력값 확인
        if (name.isEmpty() || phone.isEmpty()
                || email.isEmpty() || license.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "모든 회원 정보를 입력해주세요.");

            return;
        }

        // 입력 길이 확인
        if (name.length() > 50
                || phone.length() > 20
                || email.length() > 100
                || license.length() > 50) {

            JOptionPane.showMessageDialog(
                    this, "입력 가능한 글자 수를 초과했습니다.");

            return;
        }

        // 이메일 형식 확인
        if (!email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            JOptionPane.showMessageDialog(
                    this, "올바른 이메일을 입력해주세요.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "회원 정보를 수정하시겠습니까?",
                "정보 수정 확인",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = """
                UPDATE MEMBERS
                SET NAME = ?,
                    PHONE = ?,
                    EMAIL = ?,
                    LICENSE_NUMBER = ?
                WHERE MEMBER_ID = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            pstmt.setString(3, email);
            pstmt.setString(4, license);
            pstmt.setString(5, memberId);

            int result = pstmt.executeUpdate();

            if (result == 1) {

                JOptionPane.showMessageDialog(
                        this, "회원 정보가 수정되었습니다.");

                loadInfo();

            } else {

                JOptionPane.showMessageDialog(
                        this, "회원 정보 수정에 실패했습니다.");
            }

        } catch (SQLException e) {

            // 이메일 또는 면허번호 중복 확인
            if (e.getErrorCode() == 1) {

                JOptionPane.showMessageDialog(
                        this,
                        "이미 등록된 이메일 또는 운전면허번호입니다.");

            } else {

                JOptionPane.showMessageDialog(
                        this, "회원 정보 수정 중 오류가 발생했습니다.");
            }

            e.printStackTrace();
        }
    }

    // 비밀번호 변경
    private void changePassword() {

        JPasswordField currentPasswordField =
                new JPasswordField();

        JPasswordField newPasswordField =
                new JPasswordField();

        JPasswordField confirmPasswordField =
                new JPasswordField();

        JPanel passwordPanel = new JPanel(
                new GridLayout(3, 2, 10, 10));

        passwordPanel.add(new JLabel("현재 비밀번호"));
        passwordPanel.add(currentPasswordField);

        passwordPanel.add(new JLabel("새 비밀번호"));
        passwordPanel.add(newPasswordField);

        passwordPanel.add(new JLabel("새 비밀번호 확인"));
        passwordPanel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                passwordPanel,
                "비밀번호 변경",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String currentPassword =
                new String(currentPasswordField.getPassword());

        String newPassword =
                new String(newPasswordField.getPassword());

        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        // 입력값 확인
        if (currentPassword.isBlank()
                || newPassword.isBlank()
                || confirmPassword.isBlank()) {

            JOptionPane.showMessageDialog(
                    this, "모든 비밀번호를 입력해주세요.");

            return;
        }

        if (newPassword.length() < 8) {

            JOptionPane.showMessageDialog(
                    this, "새 비밀번호는 8자 이상이어야 합니다.");

            return;
        }

        if (!newPassword.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                    this, "새 비밀번호가 일치하지 않습니다.");

            return;
        }

        if (currentPassword.equals(newPassword)) {

            JOptionPane.showMessageDialog(
                    this, "기존 비밀번호와 다른 비밀번호를 입력해주세요.");

            return;
        }

        // 기존 비밀번호 확인 후 변경
        String sql = """
                UPDATE MEMBERS
                SET PASSWORD_HASH =
                    RAWTOHEX(STANDARD_HASH(?, 'SHA256'))
                WHERE MEMBER_ID = ?
                  AND PASSWORD_HASH =
                    RAWTOHEX(STANDARD_HASH(?, 'SHA256'))
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPassword);
            pstmt.setString(2, memberId);
            pstmt.setString(3, currentPassword);

            int count = pstmt.executeUpdate();

            if (count == 1) {

                JOptionPane.showMessageDialog(
                        this, "비밀번호가 변경되었습니다.");

            } else {

                JOptionPane.showMessageDialog(
                        this, "현재 비밀번호가 일치하지 않습니다.");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this, "비밀번호 변경 중 오류가 발생했습니다.");

            e.printStackTrace();
        }
    }
}