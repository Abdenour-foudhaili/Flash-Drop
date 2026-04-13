# Bug Condition Exploration - Counterexamples Found

## Test Execution Summary

**Date**: 2026-04-12
**Test File**: `ProductNullPriceBugConditionTest.java`
**Status**: Bug confirmed - 5 tests run, 3 failed as expected, 2 passed (threw NullPointerException)

## Counterexamples Discovered

### Type 1: NullPointerException (Crash Scenario)

**Condition**: Product with null price AND discountPercentage > 0

**Counterexample 1**: Product with null price and 20% discount
- Input: `price=null, discountPercentage=20`
- Behavior: Throws `NullPointerException` at line `price.multiply(BigDecimal.valueOf(discountPercentage))`
- Impact: HTTP 500 error, application crash
- Test: `calculateFinalPrice_shouldThrowNullPointerException_whenPriceIsNullWithDiscount` ✓ PASSED (confirmed bug)

**Counterexample 2**: Product with null price and 10% discount in DTO mapping
- Input: `price=null, discountPercentage=10`
- Behavior: Throws `NullPointerException` when `toResponseDTO()` calls `calculateFinalPrice()`
- Impact: HTTP 500 error during API response generation
- Test: `toResponseDTO_shouldThrowNullPointerException_whenProductHasNullPrice` ✓ PASSED (confirmed bug)

### Type 2: Null Return Value (Silent Bug)

**Condition**: Product with null price AND (discountPercentage <= 0 OR discountPercentage is null)

**Counterexample 3**: Product with null price and 0% discount
- Input: `price=null, discountPercentage=0`
- Expected: `BigDecimal.ZERO`
- Actual: `null` (returns null instead of safe default)
- Impact: Null value propagates to DTO, potential serialization issues
- Test: `calculateFinalPrice_shouldReturnZero_whenPriceIsNullAndDiscountIsZero` ✗ FAILED (bug confirmed)

**Counterexample 4**: Product with null price and 0% discount in DTO mapping
- Input: `price=null, discountPercentage=0`
- Expected: DTO with `finalPrice=BigDecimal.ZERO`
- Actual: DTO with `finalPrice=null`
- Impact: Invalid API response with null finalPrice field
- Test: `toResponseDTO_shouldReturnDTOWithZeroFinalPrice_whenPriceIsNullAndDiscountIsZero` ✗ FAILED (bug confirmed)

**Counterexample 5**: Product with multiple null fields
- Input: `price=null, discountPercentage=null, images=null`
- Expected: DTO with `finalPrice=BigDecimal.ZERO, images=[]`
- Actual: DTO with `finalPrice=null`
- Impact: Invalid API response with null values
- Test: `toResponseDTO_shouldReturnDTOWithZeroFinalPrice_whenMultipleFieldsAreNull` ✗ FAILED (bug confirmed)

## Root Cause Analysis

### Primary Issue: Unsafe Null Handling in calculateFinalPrice()

```java
public BigDecimal calculateFinalPrice() {
    if (discountPercentage == null || discountPercentage <= 0) {
        return price;  // BUG: Returns null when price is null
    }
    
    BigDecimal discountAmount = price  // BUG: NullPointerException when price is null
        .multiply(BigDecimal.valueOf(discountPercentage))
        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    
    return price.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);
}
```

### Bug Manifestations

1. **When discountPercentage > 0**: 
   - Code path: Enters the arithmetic calculation block
   - Result: `NullPointerException` at `price.multiply()`
   - Severity: HIGH - Application crash, HTTP 500

2. **When discountPercentage <= 0 or null**:
   - Code path: Returns `price` directly
   - Result: Returns `null` instead of safe default
   - Severity: MEDIUM - Silent bug, null propagation, potential serialization issues

## Fix Requirements

The fix must handle BOTH scenarios:

1. Add null guard at method entry: `if (price == null) return BigDecimal.ZERO;`
2. This single check will prevent both the NullPointerException AND the null return value
3. Preserve existing discount calculation logic for non-null prices

## Validation

After implementing the fix, all 5 tests should PASS:
- Tests 1-2: Should no longer throw NullPointerException, should return BigDecimal.ZERO
- Tests 3-5: Should return BigDecimal.ZERO instead of null

## Next Steps

1. ✓ Bug condition exploration complete - counterexamples documented
2. → Proceed to Task 2: Write preservation property tests (on unfixed code)
3. → Proceed to Task 3: Implement the fix
4. → Verify all tests pass after fix
