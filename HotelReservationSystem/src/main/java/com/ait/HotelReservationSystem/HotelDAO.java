
package com.ait.HotelReservationSystem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class HotelDAO {

    private SessionFactory sessionFactory;

    public HotelDAO() {
        sessionFactory = new Configuration()
                .configure()
                .addAnnotatedClass(Room.class)
                .addAnnotatedClass(Customer.class)
                .addAnnotatedClass(Booking.class)
                .buildSessionFactory();
    }

    // 1. Add Room
    public void addRoom(Room room) {

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            session.persist(room);

            transaction.commit();

            System.out.println("Room added successfully!");

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            e.printStackTrace();
        }
    }

    // 2. Add Customer
    public void addCustomer(Customer customer) {

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            session.persist(customer);

            transaction.commit();

            System.out.println("Customer added successfully!");

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            e.printStackTrace();
        }
    }

    // 3. Book Room
    public void bookRoom(int roomId, int customerId,
                         LocalDate checkIn, LocalDate checkOut) {

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            if (checkIn == null || checkOut == null ||
                    !checkOut.isAfter(checkIn)) {
                throw new IllegalArgumentException(
                        "Check-out date must be after check-in date.");
            }

            Room room = session.get(Room.class, roomId);
            Customer customer = session.get(Customer.class, customerId);

            if (room == null || customer == null) {
                throw new IllegalArgumentException(
                        "Room ID or Customer ID not found.");
            }

            if (!room.isAvailable()) {
                throw new IllegalStateException(
                        "Room is not available.");
            }

            long days = ChronoUnit.DAYS.between(checkIn, checkOut);

            double totalPrice = days * room.getPrice();

            Booking booking = new Booking(
                    room, customer, checkIn, checkOut, totalPrice);

            room.setAvailable(false);

            session.persist(booking);

            session.merge(room);

            transaction.commit();

            System.out.println("Room booked successfully!");
            System.out.println("Total Price: " + totalPrice);

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            e.printStackTrace();
        }
    }

    // 4. View Available Rooms
    public void viewAvailableRooms() {

        try (Session session = sessionFactory.openSession()) {

            List<Room> rooms = session.createQuery(
                    "FROM Room WHERE available = true",
                    Room.class).list();

            System.out.println("\nAvailable Rooms:");

            if (rooms.isEmpty()) {
                System.out.println("No available rooms.");
            }

            for (Room room : rooms) {
                System.out.println(room);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 5. View All Bookings
    public void viewAllBookings() {

        try (Session session = sessionFactory.openSession()) {

            List<Booking> bookings = session.createQuery(
                    "FROM Booking", Booking.class).list();

            System.out.println("\nAll Bookings:");

            if (bookings.isEmpty()) {
                System.out.println("No bookings found.");
            }

            for (Booking booking : bookings) {
                System.out.println(booking);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 6. Cancel Booking
    public void cancelBooking(int bookingId) {

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            Booking booking = session.get(Booking.class, bookingId);

            if (booking == null) {
                throw new IllegalArgumentException(
                        "Booking not found.");
            }

            Room room = booking.getRoom();

            room.setAvailable(true);

            session.remove(booking);

            transaction.commit();

            System.out.println("Booking cancelled successfully!");

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            e.printStackTrace();
        }
    }

    // 7. Update Booking
    public void updateBooking(int bookingId,
                              LocalDate checkIn,
                              LocalDate checkOut) {

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            if (checkIn == null || checkOut == null ||
                    !checkOut.isAfter(checkIn)) {
                throw new IllegalArgumentException(
                        "Invalid check-in or check-out dates.");
            }

            Booking booking = session.get(Booking.class, bookingId);

            if (booking == null) {
                throw new IllegalArgumentException(
                        "Booking not found.");
            }

            long days = ChronoUnit.DAYS.between(checkIn, checkOut);

            double totalPrice =
                    days * booking.getRoom().getPrice();

            booking.setCheckIn(checkIn);
            booking.setCheckOut(checkOut);
            booking.setTotalPrice(totalPrice);

            transaction.commit();

            System.out.println("Booking updated successfully!");
            System.out.println("New Total Price: " + totalPrice);

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            e.printStackTrace();
        }
    }

    // 8. Close Hibernate
    public void close() {

        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            System.out.println("Hibernate connection closed.");
        }
    }
}
