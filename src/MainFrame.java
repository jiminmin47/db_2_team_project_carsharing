
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class MainFrame extends JFrame {

    private String memberId;
    private String memberName;
    private String memberType;

    // 공통 디자인 색상
    private final Color navy = new Color(30, 41, 59);
    private final Color blue = new Color(79, 98, 205);
    private final Color background = new Color(241, 245, 249);
    private final Color textColor = new Color(30, 41, 59);
    private final Color gray = new Color(100, 116, 139);

    private JPanel contentPanel;
    private JLabel pageTitle;

    private final ArrayList<JButton> menuButtons =
            new ArrayList<>();

    public MainFrame(String memberId, String memberName,
                     String memberType) {

        this.memberId = memberId;
        this.memberName = memberName;
        this.memberType = memberType;

        // 메인 화면 설정
        setTitle("Smart Car Sharing - 차량 공유 시스템");
        setSize(1440, 900);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        // 화면 자동 최대화
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // 전체 화면 구성
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(background);
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createSidebar(), BorderLayout.WEST);

        // 오른쪽 콘텐츠 영역
        contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setBackground(background);
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 35, 30, 35));

        root.add(contentPanel, BorderLayout.CENTER);

        showHome();
    }

    // 상단 헤더 생성
    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 75));

        header.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0,
                                new Color(226, 232, 240)),
                        BorderFactory.createEmptyBorder(
                                12, 25, 12, 25)));

        // 로고 영역
        JPanel logoPanel = new JPanel(new GridLayout(2, 1));
        logoPanel.setOpaque(false);

        JLabel logo = new JLabel("SMART CAR SHARING");
        logo.setFont(new Font("맑은 고딕", Font.BOLD, 23));
        logo.setForeground(blue);

        JLabel subtitle = new JLabel("스마트 차량 공유 및 추천 시스템");
        subtitle.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        subtitle.setForeground(gray);

        logoPanel.add(logo);
        logoPanel.add(subtitle);

        header.add(logoPanel, BorderLayout.WEST);

        // 회원 정보 영역
        JPanel userPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 15, 5));
        userPanel.setOpaque(false);

        String role = "ADMIN".equals(memberType)
                ? "관리자" : "일반 회원";

        JLabel userLabel = new JLabel(
                memberName + " 님  |  " + role);

        userLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 14));
        userLabel.setForeground(textColor);

        JButton logoutButton = new JButton("로그아웃");
        logoutButton.setFont(
                new Font("맑은 고딕", Font.BOLD, 13));
        logoutButton.setForeground(blue);
        logoutButton.setBackground(
                new Color(238, 242, 255));

        logoutButton.setPreferredSize(
                new Dimension(100, 36));

        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        logoutButton.addActionListener(e -> logout());

        userPanel.add(userLabel);
        userPanel.add(logoutButton);

        header.add(userPanel, BorderLayout.EAST);

        return header;
    }

    // 왼쪽 사이드바 생성
    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(navy);
        sidebar.setPreferredSize(new Dimension(240, 0));

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(
                new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        menuPanel.setBackground(navy);
        menuPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 12, 20, 12));

        JLabel menuTitle = new JLabel(
                "ADMIN".equals(memberType)
                        ? "ADMIN MENU" : "SERVICE MENU");

        menuTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 12));
        menuTitle.setForeground(
                new Color(148, 163, 184));

        menuTitle.setBorder(
                BorderFactory.createEmptyBorder(0, 12, 15, 0));

        menuPanel.add(menuTitle);

        addMenu(menuPanel, "홈");

        // 회원 유형에 따른 메뉴 구성
        if ("ADMIN".equals(memberType)) {

            addMenu(menuPanel, "차량 관리");
            addMenu(menuPanel, "정비 등록");
            addMenu(menuPanel, "정비 완료 처리");
            addMenu(menuPanel, "차량 상태 변경 이력");

        } else {

            addMenu(menuPanel, "차량 검색");
            addMenu(menuPanel, "차량 추천");
            addMenu(menuPanel, "예약 관리");
            addMenu(menuPanel, "대여 및 반납");
            addMenu(menuPanel, "결제 관리");
            addMenu(menuPanel, "내 정보");
        }

        sidebar.add(menuPanel, BorderLayout.NORTH);

        JLabel footer = new JLabel(
                "SMART CAR SHARING",
                SwingConstants.CENTER);

        footer.setFont(
                new Font("맑은 고딕", Font.PLAIN, 11));

        footer.setForeground(
                new Color(148, 163, 184));

        footer.setBorder(
                BorderFactory.createEmptyBorder(20, 0, 25, 0));

        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    // 사이드바 메뉴 버튼 생성
    private void addMenu(JPanel panel, String text) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("맑은 고딕", Font.BOLD, 15));

        button.setForeground(
                new Color(226, 232, 240));

        button.setBackground(navy);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 52));

        button.setPreferredSize(
                new Dimension(216, 52));

        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBorder(
                BorderFactory.createEmptyBorder(0, 18, 0, 10));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        menuButtons.add(button);

        button.addActionListener(e -> {

            selectMenu(text);
            openMenu(text);
        });

        panel.add(button);
        panel.add(Box.createVerticalStrut(7));
    }

    // 선택된 메뉴 강조
    private void selectMenu(String text) {

        for (JButton button : menuButtons) {

            if (button.getText().equals(text)) {

                button.setBackground(blue);
                button.setForeground(Color.WHITE);

            } else {

                button.setBackground(navy);
                button.setForeground(
                        new Color(226, 232, 240));
            }
        }
    }

    // 홈 화면
    private void showHome() {

        contentPanel.removeAll();
        selectMenu("홈");

        JPanel titlePanel = new JPanel(
                new GridLayout(2, 1, 0, 8));

        titlePanel.setOpaque(false);

        pageTitle = new JLabel("홈");
        pageTitle.setFont(
                new Font("맑은 고딕", Font.BOLD, 30));
        pageTitle.setForeground(textColor);

        JLabel description = new JLabel(
                "스마트 차량 공유 및 추천 시스템");

        description.setFont(
                new Font("맑은 고딕", Font.PLAIN, 15));
        description.setForeground(gray);

        titlePanel.add(pageTitle);
        titlePanel.add(description);

        contentPanel.add(titlePanel, BorderLayout.NORTH);

        JPanel welcomePanel = new JPanel(
                new GridLayout(3, 1, 0, 12));

        welcomePanel.setBackground(Color.WHITE);
        welcomePanel.setBorder(
                BorderFactory.createEmptyBorder(
                        35, 35, 35, 35));

        JLabel welcome = new JLabel(
                memberName + "님, 환영합니다.");

        welcome.setFont(
                new Font("맑은 고딕", Font.BOLD, 26));
        welcome.setForeground(textColor);

        JLabel info = new JLabel(
                "ADMIN".equals(memberType)
                        ? "차량 및 정비 정보를 관리할 수 있습니다."
                        : "원하는 조건에 맞는 차량을 검색하고 예약해 보세요.");

        info.setFont(
                new Font("맑은 고딕", Font.PLAIN, 16));
        info.setForeground(gray);

        JLabel guide = new JLabel(
                "왼쪽 메뉴에서 이용할 서비스를 선택해주세요.");

        guide.setFont(
                new Font("맑은 고딕", Font.PLAIN, 14));
        guide.setForeground(gray);

        welcomePanel.add(welcome);
        welcomePanel.add(info);
        welcomePanel.add(guide);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(welcomePanel, BorderLayout.NORTH);

        contentPanel.add(body, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // 메뉴별 기능 실행
    private void openMenu(String text) {

        if ("홈".equals(text)) {

            showHome();
            return;
        }

        if ("ADMIN".equals(memberType)) {

            switch (text) {

                case "차량 관리":
                    showPage(new VehicleManageFrame());
                    break;

                case "정비 등록":
                case "정비 완료 처리":
                    showPage(new MaintenanceFrame());
                    break;

               case "차량 상태 변경 이력":
                   showPage(new VehicleHistoryFrame());
                    break;
            }

        } else {

            switch (text) {

                case "차량 검색":
                    showPage(new VehicleSearchFrame(memberId));
                    break;

                case "차량 추천":
                    showPage(new VehicleRecommendFrame(memberId));
                    break;

                case "예약 관리":
                    showPage(new ReservationManageFrame(memberId));
                    break;

                case "대여 및 반납":
                    showPage(new RentalFrame(memberId));
                    break;

                case "결제 관리":
                    showPage(new PaymentFrame(memberId));
                    break;

                case "내 정보":
                    showPage(new MyInfoFrame(memberId));
                    break;
            }
        }
    }
    // 오른쪽 콘텐츠 영역 화면 전환
    private void showPage(JPanel page) {

        contentPanel.removeAll();

        contentPanel.add(page, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // 로그아웃 처리
    private void logout() {

        int result = JOptionPane.showConfirmDialog(
                this,
                "로그아웃 하시겠습니까?",
                "로그아웃",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {

            // 기존에 열려 있는 모든 프로그램 창 종료
            for (Window window : Window.getWindows()) {
                window.dispose();
            }

            new LoginFrame().setVisible(true);
        }
    }
}
