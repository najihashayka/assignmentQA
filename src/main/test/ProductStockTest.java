package main.test;

import main.java.ProductStock;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductStock – Core Behaviors Tests (Ask A)")
class ProductStockTest {

    private ProductStock stock;

    @BeforeEach
    void setUp() {
        // onHand = 10, threshold = 3, maxCapacity = 20
        stock = new ProductStock("P1", "L1", 10, 3, 20);
    }

    // ========================= Constructor =========================

    @Test
    @Tag("sanity")
    @DisplayName("Valid constructor initializes all fields")
    void validConstructor() {
        ProductStock ps = new ProductStock("A1", "LOC-A", 5, 2, 50);

        assertAll(
                () -> assertEquals("A1", ps.getProductId()),
                () -> assertEquals("LOC-A", ps.getLocation()),
                () -> assertEquals(5, ps.getOnHand()),
                () -> assertEquals(0, ps.getReserved()),
                () -> assertEquals(5, ps.getAvailable()),
                () -> assertEquals(2, ps.getReorderThreshold()),
                () -> assertEquals(50, ps.getMaxCapacity())
        );
    }

    // productId / location validation
    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects null productId")
    void constructorRejectsNullProductId() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock(null, "L1", 10, 3, 20));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(strings = {"", "   "})
    @DisplayName("Constructor rejects blank productId")
    void constructorRejectsBlankProductId(String id) {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock(id, "L1", 10, 3, 20));
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects null location")
    void constructorRejectsNullLocation() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P1", null, 10, 3, 20));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(strings = {"", "   "})
    @DisplayName("Constructor rejects blank location")
    void constructorRejectsBlankLocation(String loc) {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P1", loc, 10, 3, 20));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(ints = {-1, -5})
    @DisplayName("Constructor rejects negative initial quantity")
    void constructorRejectsNegativeQty(int qty) {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P1", "L1", qty, 3, 20));
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects quantity exceeding max capacity")
    void constructorRejectsAboveMax() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P1", "L1", 25, 3, 20));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(ints = {0, -10})
    @DisplayName("Constructor rejects non-positive maxCapacity")
    void constructorRejectsInvalidMaxCapacity(int max) {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P1", "L1", 10, 3, max));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(ints = {-1, -3})
    @DisplayName("Constructor rejects negative reorderThreshold")
    void constructorRejectsNegativeThreshold(int threshold) {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P1", "L1", 10, threshold, 20));
    }

    // ========================= addStock =========================

    @Test
    @Tag("sanity")
    @DisplayName("addStock increases onHand normally")
    void addStockNormal() {
        stock.addStock(5);
        assertEquals(15, stock.getOnHand());
        assertEquals(15, stock.getAvailable());
    }

    @Test
    @Tag("regression")
    @DisplayName("addStock reaches exact max capacity")
    void addStockExactMax() {
        stock.addStock(10); // 10 → 20
        assertEquals(20, stock.getOnHand());
    }

    @Test
    @Tag("regression")
    @DisplayName("addStock exceeding max capacity throws")
    void addStockTooMuchThrows() {
        assertThrows(IllegalStateException.class, () -> stock.addStock(15));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(ints = {0, -3})
    @DisplayName("addStock rejects non-positive amounts")
    void addStockInvalid(int amount) {
        assertThrows(IllegalArgumentException.class, () -> stock.addStock(amount));
    }

    // ========================= reserve / releaseReservation =========================

    @Test
    @Tag("sanity")
    @DisplayName("reserve reduces available and increases reserved")
    void reserveSuccess() {
        stock.reserve(4);
        assertEquals(4, stock.getReserved());
        assertEquals(6, stock.getAvailable());
    }

    @Test
    @Tag("regression")
    @DisplayName("reserve exceeding available throws exception")
    void reserveTooMuchThrows() {
        assertThrows(IllegalStateException.class, () -> stock.reserve(20));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(ints = {0, -1})
    @DisplayName("reserve rejects non-positive values")
    void reserveInvalid(int amount) {
        assertThrows(IllegalArgumentException.class, () -> stock.reserve(amount));
    }

    @Test
    @Tag("sanity")
    @DisplayName("releaseReservation reduces reserved and increases available")
    void releaseReservationSuccess() {
        stock.reserve(7);     // reserved=7, available=3
        stock.releaseReservation(5);

        assertEquals(2, stock.getReserved());
        assertEquals(8, stock.getAvailable()); // onHand=10, reserved=2
    }

    @Test
    @Tag("regression")
    @DisplayName("releaseReservation cannot exceed reserved")
    void releaseTooMuchThrows() {
        stock.reserve(4);
        assertThrows(IllegalStateException.class,
                () -> stock.releaseReservation(10));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(ints = {0, -2})
    @DisplayName("releaseReservation rejects non-positive amounts")
    void releaseReservationInvalid(int amount) {
        stock.reserve(3);
        assertThrows(IllegalArgumentException.class,
                () -> stock.releaseReservation(amount));
    }

    // ========================= shipReserved =========================

    @Test
    @Tag("sanity")
    @DisplayName("shipReserved decreases both onHand and reserved")
    void shipReservedSuccess() {
        stock.reserve(6);       // reserved=6
        stock.shipReserved(4);  // ship 4

        assertEquals(2, stock.getReserved());
        assertEquals(6, stock.getOnHand()); // 10 - 4
    }

    @Test
    @Tag("regression")
    @DisplayName("shipReserved without reserved stock throws")
    void shipReservedNoStockThrows() {
        assertThrows(IllegalStateException.class,
                () -> stock.shipReserved(1));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(ints = {0, -1})
    @DisplayName("shipReserved rejects non-positive amount")
    void shipReservedInvalidAmount(int amount) {
        stock.reserve(3);
        assertThrows(IllegalArgumentException.class,
                () -> stock.shipReserved(amount));
    }

    // ========================= removeDamaged =========================

    @Test
    @Tag("sanity")
    @DisplayName("removeDamaged reduces onHand normally")
    void removeDamagedSuccess() {
        stock.removeDamaged(3);
        assertEquals(7, stock.getOnHand());
        assertEquals(7, stock.getAvailable());
    }

    @Test
    @Tag("regression")
    @DisplayName("removeDamaged cannot exceed onHand")
    void removeDamagedTooMuchThrows() {
        assertThrows(IllegalStateException.class,
                () -> stock.removeDamaged(50));
    }

    @ParameterizedTest
    @Tag("regression")
    @ValueSource(ints = {0, -2})
    @DisplayName("removeDamaged rejects non-positive amounts")
    void removeDamagedInvalid(int amount) {
        assertThrows(IllegalArgumentException.class,
                () -> stock.removeDamaged(amount));
    }

    @Test
    @Tag("regression")
    @DisplayName("removeDamaged adjusts reserved if it becomes > onHand")
    void removeDamagedAdjustsReservedWhenNeeded() {
        // onHand=10
        stock.reserve(8);       // reserved=8, available=2
        stock.removeDamaged(5); // onHand=5, reserved must be clamped to 5

        assertEquals(5, stock.getOnHand());
        assertEquals(5, stock.getReserved());
        assertEquals(0, stock.getAvailable());
    }

    // ========================= isReorderNeeded =========================

    @Test
    @Tag("sanity")
    @DisplayName("isReorderNeeded returns true when available < threshold")
    void reorderNeededTrue() {
        ProductStock low = new ProductStock("X", "LOC", 2, 5, 30);
        assertTrue(low.isReorderNeeded());
    }

    @Test
    @Tag("regression")
    @DisplayName("isReorderNeeded returns false when available > threshold")
    void reorderNeededFalse() {
        assertFalse(stock.isReorderNeeded()); // available=10, threshold=3
    }

    @Test
    @Tag("regression")
    @DisplayName("isReorderNeeded returns false when available == threshold")
    void reorderNeededEqualsThresholdFalse() {
        ProductStock equal = new ProductStock("Y", "LOC", 5, 5, 30);
        assertFalse(equal.isReorderNeeded()); // 5 < 5 ? false
    }

    // ========================= updateThreshold / updateCapacity =========================

    @Test
    @Tag("sanity")
    @DisplayName("updateReorderThreshold updates normally")
    void updateThreshold() {
        stock.updateReorderThreshold(8);
        assertEquals(8, stock.getReorderThreshold());
    }

    @Test
    @Tag("regression")
    @DisplayName("updateReorderThreshold rejects negative values")
    void updateThresholdNegativeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> stock.updateReorderThreshold(-5));
    }

    @Test
    @Tag("regression")
    @DisplayName("updateReorderThreshold rejects value above maxCapacity")
    void updateThresholdAboveMaxThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> stock.updateReorderThreshold(50)); // > maxCapacity=20
    }

    @Test
    @Tag("sanity")
    @DisplayName("updateMaxCapacity can increase capacity")
    void updateCapacityIncrease() {
        stock.updateMaxCapacity(100);
        assertEquals(100, stock.getMaxCapacity());
    }

    @Test
    @Tag("regression")
    @DisplayName("updateMaxCapacity cannot go below onHand")
    void updateCapacityBelowOnHandThrows() {
        assertThrows(IllegalStateException.class,
                () -> stock.updateMaxCapacity(5)); // onHand=10
    }

    @Test
    @Tag("regression")
    @DisplayName("updateMaxCapacity decreases if >= onHand")
    void updateCapacityDecreaseAllowed() {
        stock.updateMaxCapacity(12);
        assertEquals(12, stock.getMaxCapacity());
    }

    @Test
    @Tag("regression")
    @DisplayName("updateMaxCapacity clamps reorderThreshold if above new max")
    void updateCapacityClampsThreshold() {
        ProductStock ps = new ProductStock("Z", "LOC", 5, 15, 20);
        ps.updateMaxCapacity(10);        // new max < old threshold
        assertEquals(10, ps.getMaxCapacity());
        assertEquals(10, ps.getReorderThreshold()); // threshold adjusted
    }
    
}
