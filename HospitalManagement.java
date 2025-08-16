package JDBCTraining;

import java.sql.*;
import java.util.*;

class Hospital {
    Scanner inp = new Scanner(System.in);
    Connection connect;
    String role;

    Hospital(Connection connect) {
        this.connect = connect;
    }

    void login() throws SQLException {
        System.out.print("Enter Username: ");
        String username = inp.nextLine();

        System.out.print("Enter Password: ");
        String password = inp.nextLine();

        if (username.equals("Doctor") && password.equals("Doctor123")) {
            role = "doctor";
        } else if (username.equals("Patient") && password.equals("Patient123")) {
            role = "patient";
        } else {
            System.out.println("Invalid credentials");
            return;
        }

        Menu();
    }

    void Menu() throws SQLException {
        int choice;
        do {
            System.out.println("Hospital Management System");
            if (role.equals("doctor")) {
            	System.out.println("\t 1.Add a New Patient");
                System.out.println("\t 2.View all Patient");
                System.out.println("\t 3.Update Patient Details");
                System.out.println("\t 4.Delete Patient Record");
                System.out.println("\t 5.Add a new Doctor");
                System.out.println("\t 6.View all Doctors");
                System.out.println("\t 7.Book an Appointment");
                System.out.println("\t 8.View Appointments");
                System.out.println("\t 9.Delete Appointments");
                System.out.println("\t 10.Exit");
            } else if (role.equals("patient")) {
            	System.out.println("\t 1.Add a New Patient");
                System.out.println("\t 2.View all Patient");
                System.out.println("\t 3.Update Patient Details");
                System.out.println("\t 4.Delete Patient Record");
                System.out.println("\t 5.Add a new Doctor");
                System.out.println("\t 6.View all Doctors");
                System.out.println("\t 7.Book an Appointment");
                System.out.println("\t 8.View Appointments");
                System.out.println("\t 9.Delete Appointments");
                System.out.println("\t 10.Exit");
            }
            System.out.print("Enter Your Choice: ");
            choice = inp.nextInt();
            inp.nextLine();

            switch (choice) {
                case 1:
                    addPatient();
                    break;
                case 2:
                    if (role.equals("doctor")) viewPatient();
                    else {
                        System.out.println("Only doctors can access this option.");
                    }
                    break;
                case 3:
                    updatePatient();
                    break;
                case 4:
                    deletePatient();
                    break;
                case 5:
                    if (role.equals("doctor")) addDoctor();
                    else {
                        System.out.println("Only doctors can access this option.");
                    }
                    break;
                case 6:
                    viewDoctor();
                    break;
                case 7:
                    bookAppointment(connect,inp);
                    break;
                case 8:
                    viewAppointment();
                    break;
                case 9: 
                	deleteAppointment();
                	break;
                case 10:
                    Exit();
                    break;
                default:
                    System.out.println("Wrong Case Selection");
            }
        } while (choice != 10);
    }
	
	
    void addPatient() throws SQLException {
        System.out.print("Enter Patient ID: ");
        int id = inp.nextInt();
        inp.nextLine();
        String checkQuery = "SELECT id FROM PatientDetails WHERE id = ?";
        PreparedStatement checkStmt = connect.prepareStatement(checkQuery);
        checkStmt.setInt(1, id);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            System.out.println("Patient ID already exists. Please use a different ID.");
            return;
        }

        String query = "INSERT INTO PatientDetails (id, Name, Age, Disease, Contact, AdmissionDate) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connect.prepareStatement(query);

        System.out.print("Enter Patient Name: ");
        String name = inp.nextLine();

        System.out.print("Enter Patient Age: ");
        int age = inp.nextInt();
        inp.nextLine();

        System.out.print("Enter Patient Disease: ");
        String disease = inp.nextLine();

        System.out.print("Enter Patient Contact Details: ");
        String contact = inp.nextLine();

        System.out.print("Enter Patient Admission Date: ");
        String date = inp.nextLine();

        ps.setInt(1, id);
        ps.setString(2, name);
        ps.setInt(3, age);
        ps.setString(4, disease);
        ps.setString(5, contact);
        ps.setString(6, date);

        int rows = ps.executeUpdate();
        System.out.println(rows + " patient added successfully.");
    }

	
	void viewPatient() throws SQLException {
		String Query = "select * from PatientDetails";
		Statement st = connect.createStatement();
		ResultSet rs = st.executeQuery(Query);
		boolean hasPatients = false;
		while(rs.next()) {
			System.out.println("ID: " + rs.getInt("id"));
            System.out.println("Name: " + rs.getString("Name"));
            System.out.println("Age: " + rs.getInt("Age"));
            System.out.println("Disease: " + rs.getString("Disease"));
            System.out.println("Contact: " + rs.getString("Contact"));
            System.out.println("Admission Date: " + rs.getString("AdmissionDate"));
            System.out.println("----------------------");
		}
		
		if (!hasPatients) {
	        System.out.println("No patients available.");
	    }
	}
	
	void updatePatient() throws SQLException {
	    System.out.print("Enter Patient ID to update: ");
	    int id = inp.nextInt();
	    inp.nextLine(); 

	    System.out.println("What do you want to update?");
	    System.out.println("1. Name");
	    System.out.println("2. Age");
	    System.out.println("3. Disease");
	    System.out.println("4. Contact");
	    System.out.println("5. Admission Date");
	    int choice = inp.nextInt();
	    inp.nextLine(); 

	    String field = "", newValue = "";
	    int newIntValue = 0;

	    switch (choice) {
	        case 1:
	            field = "Name";
	            System.out.print("Enter new name: ");
	            newValue = inp.nextLine();
	            break;
	        case 2:
	            field = "Age";
	            System.out.print("Enter new age: ");
	            newIntValue = inp.nextInt();
	            inp.nextLine();
	            break;
	        case 3:
	            field = "Disease";
	            System.out.print("Enter new disease: ");
	            newValue = inp.nextLine();
	            break;
	        case 4:
	            field = "Contact";
	            System.out.print("Enter new contact: ");
	            newValue = inp.nextLine();
	            break;
	        case 5:
	            field = "AdmissionDate";
	            System.out.print("Enter new admission date : ");
	            newValue = inp.nextLine();
	            break;
	        default:
	            System.out.println("Invalid choice");
	            return;
	    }

	    String query = "UPDATE PatientDetails SET " + field + " = ? WHERE id = ?";
	    PreparedStatement ps = connect.prepareStatement(query);

	    if (choice == 2) {
	        ps.setInt(1, newIntValue);
	    } else {
	        ps.setString(1, newValue);
	    }

	    ps.setInt(2, id);

	    int rows = ps.executeUpdate();
	    if (rows > 0) {
	        System.out.println("Patient record updated successfully.");
	    } else {
	        System.out.println("No patient found with ID: " + id);
	    }
	}
	
	void deletePatient() throws SQLException {
	    String Query = "DELETE FROM PatientDetails WHERE id = ?";
	    PreparedStatement ps = connect.prepareStatement(Query);

	    System.out.print("Enter ID to delete: ");
	    int id = inp.nextInt();
	    ps.setInt(1, id);

	    int rows = ps.executeUpdate();  
	    if (rows > 0) {
	        System.out.println("Record deleted successfully.");
	    } else {
	        System.out.println("No patient found with that ID.");
	    }
	}
	
	void addDoctor() throws SQLException {
	    System.out.print("Enter Doctor ID: ");
	    int id = inp.nextInt();
	    inp.nextLine();

	    String checkQuery = "SELECT id FROM DoctorDetails WHERE id = ?";
	    PreparedStatement checkStmt = connect.prepareStatement(checkQuery);
	    checkStmt.setInt(1, id);
	    ResultSet rs = checkStmt.executeQuery();

	    if (rs.next()) {
	        System.out.println("Doctor ID already exists. Please use a different ID.");
	        return;
	    }

	    String query = "INSERT INTO DoctorDetails (id, Name, Specialization, Status, Contact) VALUES (?, ?, ?, ?, ?)";
	    PreparedStatement ps = connect.prepareStatement(query);

	    System.out.print("Enter Doctor Name: ");
	    String name = inp.nextLine();

	    System.out.print("Enter Doctor Specialization: ");
	    String specialization = inp.nextLine();

	    System.out.print("Enter Doctor Status: ");
	    String status = inp.nextLine();

	    System.out.print("Enter Doctor Contact Details: ");
	    String contact = inp.nextLine();

	    ps.setInt(1, id);
	    ps.setString(2, name);
	    ps.setString(3, specialization);
	    ps.setString(4, status);
	    ps.setString(5, contact);

	    int rows = ps.executeUpdate();
	    System.out.println(rows + " doctor added successfully.");
	}
	
	void viewDoctor() throws SQLException {
		String Query = "select * from DoctorDetails";
		Statement st = connect.createStatement();
		ResultSet rs = st.executeQuery(Query);
	    boolean hasDoctors = false;
		while(rs.next()) {
			System.out.println("ID: " + rs.getInt("id"));
            System.out.println("Name: " + rs.getString("Name"));
            System.out.println("Specialization: " + rs.getString("Specialization"));
            System.out.println("Status: " + rs.getString("Status"));
            System.out.println("Contact: " + rs.getString("Contact"));
            System.out.println("----------------------");
		}
		if (!hasDoctors) {
	        System.out.println("No doctors available.");
	    }
	}
	
	public static void bookAppointment(Connection connect, Scanner inp) throws SQLException {
	    System.out.println("\n--- Book Appointment ---");

	    System.out.print("Enter Patient ID: ");
	    int patientId = inp.nextInt();

	    System.out.print("Enter Doctor ID: ");
	    int doctorId = inp.nextInt();
	    inp.nextLine(); 

	    System.out.print("Enter Appointment Date : ");
	    String appointmentDate = inp.nextLine();

	    String doctorExistQuery = "SELECT Status FROM DoctorDetails WHERE id = ?";
	    PreparedStatement doctorExistStmt = connect.prepareStatement(doctorExistQuery);
	    doctorExistStmt.setInt(1, doctorId);

	    try (ResultSet doctorExistRs = doctorExistStmt.executeQuery()) {
	        if (!doctorExistRs.next()) {
	            System.out.println("Doctor ID not found!");
	            return;
	        } else {
	            String status = doctorExistRs.getString("Status");
	            if (!"Available".equalsIgnoreCase(status)) {
	                System.out.println("Doctor is not available!");
	                return;
	            }
	        }
	    }


	    String patientQuery = "SELECT name FROM PatientDetails WHERE id = ?";
	    PreparedStatement patientStmt = connect.prepareStatement(patientQuery);
	    patientStmt.setInt(1, patientId);
	    ResultSet patientRs = patientStmt.executeQuery();
	    if (!patientRs.next()) {
	        System.out.println("Patient ID not found!");
	        return;
	    }

	    String insertQuery = "INSERT INTO Appointments (doctor_id, patient_id, date) VALUES (?, ?, ?)";
	    PreparedStatement insertStmt = connect.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
	    insertStmt.setInt(1, doctorId);
	    insertStmt.setInt(2, patientId);
	    insertStmt.setString(3, appointmentDate);

	    int rows = insertStmt.executeUpdate();
	    if (rows > 0) {
	        ResultSet generatedKeys = insertStmt.getGeneratedKeys();
	        if (generatedKeys.next()) {
	            int appointmentId = generatedKeys.getInt(1);
	            System.out.println("Appointment booked successfully! Appointment ID: " + appointmentId);
	        }
	    } else {
	        System.out.println("Failed to book appointment.");
	    }
	}
	
	void viewAppointment() throws SQLException {
	    String query = "SELECT a.appointment_id, p.Name AS patient_name, d.Name AS doctor_name, a.date " +
	                   "FROM Appointments a " +
	                   "JOIN PatientDetails p ON a.patient_id = p.id " +
	                   "JOIN DoctorDetails d ON a.doctor_id = d.id";

	    Statement stmt = connect.createStatement();
	    ResultSet rs = stmt.executeQuery(query);

	    boolean hasAppointments = false;

	    System.out.printf("%-15s %-20s %-20s %-15s%n", "Appointment ID", "Doctor Name", "Patient Name", "Date");
	    System.out.println("-------------------------------------------------------------------------------");

	    while (rs.next()) {
	        hasAppointments = true;
	        System.out.printf("%-15d %-20s %-20s %-15s%n",
	                rs.getInt("appointment_id"),
	                rs.getString("doctor_name"),
	                rs.getString("patient_name"),
	                rs.getString("date"));
	    }

	    if (!hasAppointments) {
	        System.out.println("No appointments found.");
	    }
	}
	
	void deleteAppointment() throws SQLException {
	    Scanner sc = new Scanner(System.in);
	    System.out.print("Enter Appointment ID to delete: ");
	    int appointmentId = sc.nextInt();

	    String checkQuery = "SELECT * FROM Appointments WHERE appointment_id = ?";
	    PreparedStatement checkStmt = connect.prepareStatement(checkQuery);
	    checkStmt.setInt(1, appointmentId);
	    ResultSet rs = checkStmt.executeQuery();

	    if (!rs.next()) {
	        System.out.println("Appointment with ID " + appointmentId + " not found.");
	        return;
	    }

	    System.out.print("Are you sure you want to delete this appointment? (yes/no): ");
	    String confirm = sc.next();
	    if (!confirm.equalsIgnoreCase("yes")) {
	        System.out.println("Deletion cancelled.");
	        return;
	    }

	    String deleteQuery = "DELETE FROM Appointments WHERE appointment_id = ?";
	    PreparedStatement deleteStmt = connect.prepareStatement(deleteQuery);
	    deleteStmt.setInt(1, appointmentId);

	    int rowsAffected = deleteStmt.executeUpdate();

	    if (rowsAffected > 0) {
	        System.out.println("Appointment deleted successfully.");
	    } else {
	        System.out.println("Failed to delete appointment.");
	    }
	}

	void Exit() {
	    
	    if ("doctor".equalsIgnoreCase(role)) {
	        System.out.println("Thank you for your service, Doctor!");
	        System.out.println("We wish your patient a speedy recovery!");
	    } else if ("patient".equalsIgnoreCase(role)) {
	        System.out.println("Thank you for visiting!");
	        System.out.println("Get well soon!");
	    } else {
	        System.out.println("Goodbye!");
	    }
	   
	}

}

public class DoctorAppointmentBooking {
    public static void main(String[] args) throws SQLException {
        Scanner inp = new Scanner(System.in);
        String url = "jdbc:mysql://127.0.0.1:3306/Hospital";
        String username = "root";
        String password = "1234";
        Connection connect = DriverManager.getConnection(url, username, password);
        Hospital obj = new Hospital(connect);
        obj.login();
    }
}
