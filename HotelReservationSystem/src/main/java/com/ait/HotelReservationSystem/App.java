
package com.ait.HotelReservationSystem;

import java.util.Scanner;
import java.time.LocalDate;

public class App {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        HotelDAO dao = new HotelDAO();

        int choice=0;

        do {

            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. Add Room");
            System.out.println("2. Add Customer");
            System.out.println("3. Book Room");
            System.out.println("4. View Available Rooms");
            System.out.println("5. View All Bookings");
            System.out.println("6. Cancel Booking");
            System.out.println("7. Update Booking");
            System.out.println("8. Exit");

            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {

                case 1:

                    System.out.print("Enter room number: ");
                    int roomNumber = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter room type: ");
                    String roomType = sc.nextLine();

                    System.out.print("Enter room price: ");
                    double price = Double.parseDouble(sc.nextLine());

                    Room room = new Room(
                            roomNumber, roomType, price);

                    dao.addRoom(room);

                    break;

                case 2:

                    System.out.print("Enter customer name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter email: ");
                    String email = sc.nextLine();

                    System.out.print("Enter phone number: ");
                    String phone = sc.nextLine();

                    Customer customer = new Customer(
                            name, email, phone);

                    dao.addCustomer(customer);

                    break;

                case 3:

                    System.out.print("Enter room ID: ");
                    int roomId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter customer ID: ");
                    int customerId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter check-in date (YYYY-MM-DD): ");
                    LocalDate checkIn = LocalDate.parse(sc.nextLine());

                    System.out.print("Enter check-out date (YYYY-MM-DD): ");
                    LocalDate checkOut = LocalDate.parse(sc.nextLine());

                    dao.bookRoom(
                            roomId, customerId, checkIn, checkOut);

                    break;

                case 4:

                    dao.viewAvailableRooms();

                    break;

                case 5:

                    dao.viewAllBookings();

                    break;

                case 6:

                    System.out.print("Enter booking ID to cancel: ");
                    int cancelId = Integer.parseInt(sc.nextLine());

                    dao.cancelBooking(cancelId);

                    break;

                case 7:

                    System.out.print("Enter booking ID: ");
                    int updateId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter new check-in date (YYYY-MM-DD): ");
                    LocalDate newCheckIn = LocalDate.parse(sc.nextLine());

                    System.out.print("Enter new check-out date (YYYY-MM-DD): ");
                    LocalDate newCheckOut = LocalDate.parse(sc.nextLine());

                    dao.updateBooking(
                            updateId, newCheckIn, newCheckOut);

                    break;

                case 8:

                    System.out.println("Thank you for using Hotel Reservation System!");

                    break;

                default:

                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 8);

        dao.close();
        sc.close();
    }
}
