# Implementation Plan

- [x] 1. Write bug condition exploration test
  - **Property 1: Bug Condition** - Null Price NullPointerException
  - **CRITICAL**: This test MUST FAIL on unfixed code - failure confirms the bug exists
  - **DO NOT attempt to fix the test or the code when it fails**
  - **NOTE**: This test encodes the expected behavior - it will validate the fix when it passes after implementation
  - **GOAL**: Surface counterexamples that demonstrate the bug exists
  - **Scoped PBT Approach**: Scope the property to concrete failing cases: products with null price fields
  - Test that calculateFinalPrice() throws NullPointerException when price is null
  - Test that toResponseDTO() throws NullPointerException when mapping products with null price
  - Test cases: null price with discount, null price without discount, null price with null images
  - Run test on UNFIXED code
  - **EXPECTED OUTCOME**: Test FAILS with NullPointerException (this is correct - it proves the bug exists)
  - Document counterexamples found: specific products that trigger NullPointerException
  - Mark task complete when test is written, run, and failure is documented
  - _Requirements: 1.1, 1.2, 1.3_

- [x] 2. Write preservation property tests (BEFORE implementing fix)
  - **Property 2: Preservation** - Valid Price Calculation and Mapping
  - **IMPORTANT**: Follow observation-first methodology
  - Observe behavior on UNFIXED code for products with non-null prices
  - Observe: Products with valid prices calculate finalPrice correctly using discount formula
  - Observe: Products with valid flash sale dates determine status correctly
  - Observe: Products with valid images return images list unchanged
  - Write property-based tests capturing observed behavior patterns:
    - For all products with non-null price, finalPrice = price * (1 - discountPercentage/100)
    - For all products with valid flash sale dates, status calculation matches current time logic
    - For all products with non-null images, images list is preserved in DTO
  - Property-based testing generates many test cases for stronger guarantees
  - Run tests on UNFIXED code
  - **EXPECTED OUTCOME**: Tests PASS (this confirms baseline behavior to preserve)
  - Mark task complete when tests are written, run, and passing on unfixed code
  - _Requirements: 3.1, 3.2, 3.3, 3.4_

- [x] 3. Fix for null price NullPointerException in Product entity

  - [x] 3.1 Implement the fix in calculateFinalPrice() method
    - Add null guard at method entry: `if (price == null) return BigDecimal.ZERO;`
    - Preserve existing discount calculation logic for non-null prices
    - Verify getImages() method properly handles null images field with fallback logic
    - Consider adding debug logging when null price is encountered
    - _Bug_Condition: isBugCondition(input) where input.price == NULL OR input.images == NULL_
    - _Expected_Behavior: calculateFinalPrice() returns BigDecimal.ZERO for null price without throwing exception_
    - _Preservation: Products with non-null price continue to calculate finalPrice using discount formula; flash sale logic unchanged; images handling unchanged_
    - _Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 3.1, 3.2, 3.3, 3.4_

  - [x] 3.2 Verify bug condition exploration test now passes
    - **Property 1: Expected Behavior** - Null Price Safe Default
    - **IMPORTANT**: Re-run the SAME test from task 1 - do NOT write a new test
    - The test from task 1 encodes the expected behavior
    - When this test passes, it confirms the expected behavior is satisfied
    - Run bug condition exploration test from step 1
    - **EXPECTED OUTCOME**: Test PASSES (confirms bug is fixed - no more NullPointerException)
    - Verify calculateFinalPrice() returns BigDecimal.ZERO for null price
    - Verify toResponseDTO() successfully maps products with null price
    - _Requirements: 2.1, 2.2, 2.3_

  - [x] 3.3 Verify preservation tests still pass
    - **Property 2: Preservation** - Valid Price Calculation and Mapping
    - **IMPORTANT**: Re-run the SAME tests from task 2 - do NOT write new tests
    - Run preservation property tests from step 2
    - **EXPECTED OUTCOME**: Tests PASS (confirms no regressions)
    - Confirm all tests still pass after fix (no regressions in price calculation, flash sale logic, images handling)
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

- [ ] 4. Checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.
