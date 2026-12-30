package com.uniserve.booking;

import java.util.LinkedHashMap;
import java.util.Map;

// TEMPORARY: the same sample users and facilities as the frontend.
// Member 1 (login) and Member 2 (facilities) replace this later.
public class SampleData {

    // Facilities in this group are open to every faculty
    private static final String SHARED = "Shared campus halls";

    public record User(String userId, String fullName, String role, String faculty) {

        public boolean canBook() {
            return role.equals("STUDENT") || role.equals("ACADEMIC_STAFF");
        }

        public boolean canReview() {
            return role.equals("ADMIN_OFFICER") || role.equals("SYS_ADMIN");
        }

        // Students can use only their own faculty's facilities and the shared ones
        public boolean canUse(Facility facility) {
            return !role.equals("STUDENT")
                    || facility.faculty().equals(SHARED)
                    || facility.faculty().equals(faculty);
        }
    }

    public record Facility(String name, String faculty) {
    }

    // Key = the token that the frontend's sample login gives
    public static final Map<String, User> USERS = Map.of(
            "Bearer mock.U001", new User("U001", "Nethmi Perera", "STUDENT", "Faculty of Computing"),
            "Bearer mock.U002", new User("U002", "Dr. Ruwan Silva", "ACADEMIC_STAFF", "Faculty of Computing"),
            "Bearer mock.U003", new User("U003", "Chamari Fernando", "ADMIN_OFFICER", "Central Stores"),
            "Bearer mock.U005", new User("U005", "Dilani Jayasuriya", "SYS_ADMIN", "Faculty of Computing"),
            "Bearer mock.U009", new User("U009", "Ishara Gunasekara", "STUDENT", "Faculty of Applied Sciences"),
            "Bearer mock.U010", new User("U010", "Dr. Malini Rathnayake", "ACADEMIC_STAFF", "Faculty of Management"));

    // Key = facility ID
    public static final Map<String, Facility> FACILITIES = new LinkedHashMap<>();

    static {
        FACILITIES.put("F01", new Facility("Main Auditorium", SHARED));
        FACILITIES.put("F03", new Facility("Lecture Hall B2", SHARED));
        FACILITIES.put("F06", new Facility("Physics Laboratory", SHARED));
        FACILITIES.put("F07", new Facility("Board Room", SHARED));
        FACILITIES.put("F08", new Facility("Discussion Room 3", SHARED));
        FACILITIES.put("F09", new Facility("Indoor Sports Hall", SHARED));

        addFaculty(100, "Faculty of Computing", "Computing",
                "Computer Lab 1", "Computer Lab 2", "Networking Lab",
                "Software Engineering Lab", "Multimedia Lab");
        addFaculty(200, "Faculty of Engineering", "Engineering",
                "Civil Engineering Lab", "Electronics Lab", "Mechanical Workshop",
                "Fluid Mechanics Lab", "CAD Lab");
        addFaculty(300, "Faculty of Medicine", "Medicine",
                "Anatomy Lab", "Clinical Skills Lab", "Physiology Lab",
                "Microbiology Lab", "Biochemistry Lab");
        addFaculty(400, "Faculty of Humanities and Social Sciences", "Humanities",
                "Language Lab 1", "Language Lab 2", "Geography and GIS Lab",
                "Media Studio", "Digital Humanities Lab");
        addFaculty(500, "Faculty of Technology", "Technology",
                "Robotics Lab", "Biosystems Lab", "Materials Lab",
                "Automation Lab", "ICT Lab");
        addFaculty(600, "Faculty of Management", "Management",
                "Business Computer Lab", "Accounting Lab", "Finance and Trading Lab",
                "Marketing Research Lab", "Entrepreneurship Lab");
    }

    // Each faculty has 4 large halls, 4 mini halls and its labs.
    // For Computing (100): F101-F104 large halls, F105-F108 mini halls, F109 onwards labs.
    private static void addFaculty(int number, String faculty, String shortName, String... labs) {
        for (int i = 1; i <= 4; i++) {
            FACILITIES.put("F" + (number + i), new Facility(shortName + " Large Hall " + i, faculty));
            FACILITIES.put("F" + (number + 4 + i), new Facility(shortName + " Mini Hall " + i, faculty));
        }
        for (int i = 0; i < labs.length; i++) {
            FACILITIES.put("F" + (number + 9 + i), new Facility(labs[i], faculty));
        }
    }
}
