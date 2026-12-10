
package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleTest {

    @Test
    void shouldCreateValidObstacle() {
        Vehicle vehicle = new Vehicle(
                "O01",
                VehicleType.OBSTACLE,
                null,
                new Position(1, 1),
                Orientation.HORIZONTAL,
                2
        );

        assertEquals("O01", vehicle.id());
        assertEquals(VehicleType.OBSTACLE, vehicle.vehicleType());
        assertNull(vehicle.heroCar());
        assertEquals(2, vehicle.length());
    }

    @Test
    void shouldCreateValidACar() {
        Vehicle vehicle = new Vehicle(
                "A01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(1, 1),
                Orientation.HORIZONTAL,
                2
        );

        assertEquals(VehicleType.HERO, vehicle.vehicleType());
        assertEquals(HeroCar.A_CAR, vehicle.heroCar());
    }

    @Test
    void shouldCreateValidBCar() {
        Vehicle vehicle = new Vehicle(
                "B01",
                VehicleType.HERO,
                HeroCar.B_CAR,
                new Position(3, 3),
                Orientation.HORIZONTAL,
                2
        );

        assertEquals(VehicleType.HERO, vehicle.vehicleType());
        assertEquals(HeroCar.B_CAR, vehicle.heroCar());
    }

    @Test
    void shouldRejectHeroWithoutIdentity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicle(
                        "A01",
                        VehicleType.HERO,
                        null,
                        new Position(1, 1),
                        Orientation.HORIZONTAL,
                        2
                )
        );
    }

    @Test
    void shouldRejectObstacleWithHeroIdentity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicle(
                        "O01",
                        VehicleType.OBSTACLE,
                        HeroCar.A_CAR,
                        new Position(1, 1),
                        Orientation.HORIZONTAL,
                        2
                )
        );
    }

    @Test
    void shouldRejectInvalidLength() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicle(
                        "O01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(1, 1),
                        Orientation.HORIZONTAL,
                        4
                )
        );
    }

    @Test
    void shouldRejectEmptyId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicle(
                        "",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(1, 1),
                        Orientation.HORIZONTAL,
                        2
                )
        );
    }

    @Test
    void shouldReturnOccupiedPositionAtOffset() {
        Vehicle horizontal = new Vehicle(
                "H01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(2, 1),
                Orientation.HORIZONTAL,
                3
        );
        Vehicle vertical = new Vehicle(
                "V01",
                VehicleType.OBSTACLE,
                null,
                new Position(1, 4),
                Orientation.VERTICAL,
                2
        );

        assertEquals(new Position(2, 1), horizontal.occupiedPositionAt(0));
        assertEquals(new Position(2, 3), horizontal.occupiedPositionAt(2));
        assertEquals(new Position(1, 4), vertical.occupiedPositionAt(0));
        assertEquals(new Position(2, 4), vertical.occupiedPositionAt(1));
    }

    @Test
    void shouldRejectOccupiedPositionOffsetOutsideVehicleLength() {
        Vehicle vehicle = new Vehicle(
                "H01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(1, 1),
                Orientation.HORIZONTAL,
                2
        );

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> vehicle.occupiedPositionAt(-1)
        );
        assertThrows(
                IndexOutOfBoundsException.class,
                () -> vehicle.occupiedPositionAt(2)
        );
    }

    @Test
    void shouldCreateVehicleCopyAtNewPosition() {
        Vehicle original = new Vehicle(
                "A01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(1, 2),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle updated = original.withPosition(new Position(3, 4));

        assertEquals(new Position(1, 2), original.position());
        assertEquals(new Position(3, 4), updated.position());
        assertEquals(original.id(), updated.id());
        assertEquals(original.vehicleType(), updated.vehicleType());
        assertEquals(original.heroCar(), updated.heroCar());
        assertEquals(original.orientation(), updated.orientation());
        assertEquals(original.length(), updated.length());
        assertFalse(original == updated);
    }

    @Test
    void shouldRejectNullPositionWhenCreatingUpdatedVehicle() {
        Vehicle vehicle = new Vehicle(
                "A01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(1, 2),
                Orientation.HORIZONTAL,
                2
        );

        assertThrows(
                NullPointerException.class,
                () -> vehicle.withPosition(null)
        );
    }

    @Test
    void shouldDetectOccupiedHorizontalPosition() {
        Vehicle vehicle = new Vehicle(
                "O01",
                VehicleType.OBSTACLE,
                null,
                new Position(1, 1),
                Orientation.HORIZONTAL,
                3
        );

        assertTrue(vehicle.occupies(new Position(1, 1)));
        assertTrue(vehicle.occupies(new Position(1, 2)));
        assertTrue(vehicle.occupies(new Position(1, 3)));
        assertFalse(vehicle.occupies(new Position(1, 4)));
        assertFalse(vehicle.occupies(new Position(2, 2)));
    }

    @Test
    void shouldDetectOccupiedVerticalPosition() {
        Vehicle vehicle = new Vehicle(
                "B01",
                VehicleType.OBSTACLE,
                null,
                new Position(1, 2),
                Orientation.VERTICAL,
                2
        );

        assertTrue(vehicle.occupies(new Position(1, 2)));
        assertTrue(vehicle.occupies(new Position(2, 2)));
        assertFalse(vehicle.occupies(new Position(3, 2)));
        assertFalse(vehicle.occupies(new Position(1, 3)));
    }
}
