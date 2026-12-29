import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardReportService {

    public void getDashboardByRole(String role) {
        try (Connection conn = DatabaseManager.getConnection()) {
            switch (role.toUpperCase()) {
                case "MANAGEMENT":
                    System.out.println("=== UNIVERSITY MANAGEMENT DASHBOARD ===");
                    printCount(conn, "SELECT COUNT(*) FROM facilities", "Total Registered Facilities");
                    printCount(conn, "SELECT COUNT(*) FROM bookings WHERE status = 'APPROVED'", "Approved Facility Bookings");
                    printCount(conn, "SELECT COUNT(*) FROM maintenance_requests WHERE status != 'COMPLETED'", "Pending Maintenance Requests");
                    printCount(conn, "SELECT COUNT(*) FROM maintenance_requests WHERE status = 'COMPLETED'", "Completed Maintenance Requests");
                    printCount(conn, "SELECT COUNT(*) FROM assets", "Total University Assets");
                    break;

                case "ADMIN_OFFICER":
                    System.out.println("=== ADMINISTRATIVE OFFICER DASHBOARD ===");
                    printCount(conn, "SELECT COUNT(*) FROM bookings WHERE status = 'PENDING'", "Bookings Awaiting Approval");
                    printCount(conn, "SELECT COUNT(*) FROM bookings WHERE status = 'APPROVED' AND booking_date = CURDATE()", "Today's Reservations");
                    printCount(conn, "SELECT COUNT(*) FROM facilities", "Total Facilities");
                    break;

                case "MAINTENANCE":
                    System.out.println("=== MAINTENANCE PERSONNEL DASHBOARD ===");
                    printCount(conn, "SELECT COUNT(*) FROM maintenance_requests WHERE status = 'ASSIGNED'", "Assigned Tasks");
                    printCount(conn, "SELECT COUNT(*) FROM maintenance_requests WHERE status IN ('SUBMITTED', 'IN_PROGRESS')", "Pending / In-Progress Requests");
                    printCount(conn, "SELECT COUNT(*) FROM maintenance_requests WHERE status = 'COMPLETED'", "Completed Activities");
                    break;

                default:
                    System.out.println("Unknown role: " + role);
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void printCount(Connection conn, String sql, String label) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                System.out.println(label + ": " + rs.getInt(1));
            }
        }
    }
    public void getReportByType(String type) {
        try (Connection conn = DatabaseManager.getConnection()) {
            switch (type.toUpperCase()) {
                case "UTILIZATION":
                    System.out.println("=== FACILITY UTILIZATION REPORT ===");
                    String utilSql = "SELECT f.name, COUNT(b.booking_ref) AS total_bookings " +
                            "FROM facilities f " +
                            "LEFT JOIN bookings b ON f.facility_id = b.facility_id " +
                            "GROUP BY f.name";
                    try (PreparedStatement stmt = conn.prepareStatement(utilSql);
                         ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            System.out.println(rs.getString("name") + " -> Bookings: " + rs.getInt("total_bookings"));
                        }
                    }
                    break;

                case "MAINTENANCE":
                    System.out.println("=== MAINTENANCE PERFORMANCE REPORT ===");
                    String maintSql = "SELECT status, COUNT(*) AS count " +
                            "FROM maintenance_requests GROUP BY status";
                    try (PreparedStatement stmt = conn.prepareStatement(maintSql);
                         ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            System.out.println("Status " + rs.getString("status") + ": " + rs.getInt("count"));
                        }
                    }
                    break;

                case "INVENTORY":
                    System.out.println("=== ASSET INVENTORY REPORT ===");
                    String assetSql = "SELECT status, COUNT(*) AS count FROM assets GROUP BY status";
                    try (PreparedStatement stmt = conn.prepareStatement(assetSql);
                         ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            System.out.println("Asset Status " + rs.getString("status") + ": " + rs.getInt("count"));
                        }
                    }
                    break;

                default:
                    System.out.println("Unknown report type: " + type);
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    public static void main(String[] args) {
        DashboardReportService service = new DashboardReportService();
        service.getDashboardByRole("MANAGEMENT");
        System.out.println();
        service.getDashboardByRole("ADMIN_OFFICER");
        System.out.println();
        service.getDashboardByRole("MAINTENANCE");
        System.out.println();
        service.getReportByType("UTILIZATION");
        System.out.println();
        service.getReportByType("MAINTENANCE");
        System.out.println();
        service.getReportByType("INVENTORY");
    }
}