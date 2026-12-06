import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Oracle 데이터베이스 접속 정보
    private static final String URL =
            "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String USER = "CARSHARE";
    private static final String PASSWORD = "1234";

    // 데이터베이스 연결 메소드
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // 데이터베이스 연결 테스트
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Oracle 데이터베이스 연결 성공!");
        } catch (SQLException e) {
            System.out.println("데이터베이스 연결 실패!");
            e.printStackTrace();
        }
    }
}