/*
 * Copyright 2011-Present Author or Authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.cp.build.tools.api.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.io.File;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Spliterator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Unit Tests for {@link Utils}.
 *
 * @author John Blum
 * @see org.junit.jupiter.api.Test
 * @see org.mockito.Mockito
 * @see org.cp.build.tools.api.support.Utils
 * @since 2.0.0
 */
public class UtilsUnitTests {

  @Test
  void atEpochIsCorrect() {

    LocalDateTime epoch = Utils.atEpoch();

    assertThat(epoch).isNotNull();
    assertThat(epoch.getYear()).isEqualTo(1970);
    assertThat(epoch.getMonth()).isEqualTo(Month.JANUARY);
    assertThat(epoch.getDayOfMonth()).isEqualTo(1);
    assertThat(epoch.getHour()).isZero();
    assertThat(epoch.getMinute()).isZero();
    assertThat(epoch.getSecond()).isZero();
    assertThat(epoch.getNano()).isZero();
  }

  @Test
  @SuppressWarnings("unchecked")
  void getReturnsNonNullValue() {

    Supplier<Object> mockSupplier = mock(Supplier.class);

    assertThat(Utils.get("test", mockSupplier)).isEqualTo("test");

    verifyNoInteractions(mockSupplier);
  }

  @Test
  @SuppressWarnings("unchecked")
  void getReturnsSuppliedValue() {

    Supplier<Object> mockSupplier = mock(Supplier.class);

    doReturn("mock").when(mockSupplier).get();

    assertThat(Utils.get(null, mockSupplier)).isEqualTo("mock");

    verify(mockSupplier, times(1)).get();
    verifyNoMoreInteractions(mockSupplier);
  }

  @Test
  @SuppressWarnings("unchecked")
  void getIntReturnsInt() {

    Supplier<Integer> mockSupplier = mock(Supplier.class);

    assertThat(Utils.getInt(1, mockSupplier)).isOne();
    assertThat(Utils.getInt(-1, mockSupplier)).isEqualTo(-1);
    assertThat(Utils.getInt(10, mockSupplier)).isEqualTo(10);

    verifyNoInteractions(mockSupplier);
  }

  @Test
  @SuppressWarnings("unchecked")
  void getIntReturnsSuppliedInt() {

    Supplier<Integer> mockSupplier = mock(Supplier.class);

    doReturn(101).when(mockSupplier).get();

    assertThat(Utils.getInt(0, mockSupplier)).isEqualTo(101);

    verify(mockSupplier, times(1)).get();
    verifyNoMoreInteractions(mockSupplier);
  }

  @Test
  @SuppressWarnings("unchecked")
  void getStringReturnsString() {

    Supplier<String> mockSupplier = mock(Supplier.class);

    assertThat(Utils.getString("test", mockSupplier)).isEqualTo("test");

    verifyNoInteractions(mockSupplier);
  }

  @Test
  @SuppressWarnings("unchecked")
  void getStringReturnsSuppliedString() {

    Supplier<String> mockSupplier = mock(Supplier.class);

    doReturn("mock").when(mockSupplier).get();

    assertThat(Utils.getString(null, mockSupplier)).isEqualTo("mock");

    verify(mockSupplier, times(1)).get();
    verifyNoMoreInteractions(mockSupplier);
  }

  @Test
  void getSpacesIsCorrect() {

    for (int length = 0; length < 101; length++) {
      assertThat(Utils.getSpaces(length)).hasSize(length);
    }
  }

  @Test
  void invertIsCorrect() {

    assertThat(Utils.negate(1)).isLessThan(0);
    assertThat(Utils.negate(-1)).isGreaterThan(0);
    assertThat(Utils.negate(0)).isZero();
  }

  @Test
  void isStringSetReturnsTrue() {

    assertThat(Utils.isSet("test")).isTrue();
    assertThat(Utils.isSet("", "test")).isTrue();
    assertThat(Utils.isSet("", "test", "  ")).isTrue();
    assertThat(Utils.isSet("", "test", "  ", null)).isTrue();
  }

  @Test
  void isStringSetReturnsFalse() {

    assertThat(Utils.isSet((String) null)).isFalse();
    assertThat(Utils.isSet(null, "")).isFalse();
    assertThat(Utils.isSet(null, "", "  ")).isFalse();
  }

  @Test
  void isStringNotSetSetReturnsFalse() {

    assertThat(Utils.isNotSet("test")).isFalse();
    assertThat(Utils.isNotSet("", "test")).isFalse();
    assertThat(Utils.isNotSet("", "test", "  ")).isFalse();
    assertThat(Utils.isNotSet("", "test", "  ", null)).isFalse();
  }

  @Test
  void isStringNotSetReturnsTrue() {

    assertThat(Utils.isNotSet((String) null)).isTrue();
    assertThat(Utils.isNotSet(null, "")).isTrue();
    assertThat(Utils.isNotSet(null, "", "  ")).isTrue();
  }

  @Test
  void newLine() {
    assertThat(Utils.newLine()).isEqualTo("\n");
  }

  @Test
  void newLineAfter() {
    assertThat(Utils.newLineAfter("test")).isEqualTo("test\n");
  }

  @Test
  void newLineBefore() {
    assertThat(Utils.newLineBefore("test")).isEqualTo("\ntest");
  }

  @Test
  void newLineBeforeAfter() {
    assertThat(Utils.newLineBeforeAfter("test")).isEqualTo("\ntest\n");
  }

  @Test
  void nullSafeIsDirectoryWithDirectory() {

    File mockDirectory = mock(File.class);

    doReturn(true).when(mockDirectory).isDirectory();

    assertThat(Utils.nullSafeIsDirectory(mockDirectory)).isTrue();

    verify(mockDirectory, times(1)).isDirectory();
    verifyNoMoreInteractions(mockDirectory);
  }

  @Test
  void nullSafeIsDirectoryWithFile() {

    File mockDirectory = mock(File.class);

    doReturn(false).when(mockDirectory).isDirectory();

    assertThat(Utils.nullSafeIsDirectory(mockDirectory)).isFalse();

    verify(mockDirectory, times(1)).isDirectory();
    verifyNoMoreInteractions(mockDirectory);
  }

  @Test
  void nullSafeIsDirectoryWithNull() {
    assertThat(Utils.nullSafeIsDirectory("/path/to//directory")).isFalse();
  }

  @Test
  void nullSafeIsDirectoryWithObject() {
    assertThat(Utils.nullSafeIsDirectory("/path/to//directory")).isFalse();
  }

  @Test
  void nullSafeIsFileWithFile() {

    File mockFile = mock(File.class);

    doReturn(true).when(mockFile).isFile();

    assertThat(Utils.nullSafeIsFile(mockFile)).isTrue();

    verify(mockFile, times(1)).isFile();
    verifyNoMoreInteractions(mockFile);
  }

  @Test
  void nullSafeIsFileWithNonFile() {

    File mockFile = mock(File.class);

    doReturn(false).when(mockFile).isFile();

    assertThat(Utils.nullSafeIsFile(mockFile)).isFalse();

    verify(mockFile, times(1)).isFile();
    verifyNoMoreInteractions(mockFile);
  }

  @Test
  void nullSafeIsFileWithNull() {
    assertThat(Utils.nullSafeIsFile(null)).isFalse();
  }

  @Test
  void nullSafeIsFileWithObject() {
    assertThat(Utils.nullSafeIsFile(new Object())).isFalse();
  }

  @Test
  void nullSafeFileArrayWithFileArray() {

    File[] array = new File[0];

    assertThat(Utils.nullSafeFileArray(array)).isSameAs(array);
  }

  @Test
  void nullSafeFileArrayWithNullFileArray() {
    assertThat(Utils.nullSafeFileArray(null)).isNotNull().isEmpty();
  }

  @Test
  void nullSafeIterableWithIterable() {

    Iterable<?> mockIterable = mock(Iterable.class);

    assertThat(Utils.nullSafeIterable(mockIterable)).isSameAs(mockIterable);

    verifyNoInteractions(mockIterable);
  }

  @Test
  void nullSafeIterableWithNullIterable() {
    assertThat(Utils.nullSafeIterable(null)).isNotNull().isEmpty();
  }

  @Test
  void nullSafeMatchingPredicateWithPredicate() {

    Predicate<?> mockPredicate = mock(Predicate.class);

    assertThat(Utils.nullSafeMatchingPredicate(mockPredicate)).isSameAs(mockPredicate);

    verifyNoInteractions(mockPredicate);
  }

  @Test
  void nullSafeMatchingPredicateWithNullPredicate() {

    Predicate<Object> predicate = Utils.nullSafeMatchingPredicate(null);

    assertThat(predicate).isNotNull();
    assertThat(predicate.test("mock")).isTrue();
  }

  @Test
  void nullSafeNonMatchingPredicateWithPredicate() {

    Predicate<?> mockPredicate = mock(Predicate.class);

    assertThat(Utils.nullSafeNonMatchingPredicate(mockPredicate)).isSameAs(mockPredicate);

    verifyNoInteractions(mockPredicate);
  }

  @Test
  void nullSafeNonMatchingPredicateWithNullPredicate() {

    Predicate<Object> predicate = Utils.nullSafeNonMatchingPredicate(null);

    assertThat(predicate).isNotNull();
    assertThat(predicate.test("mock")).isFalse();
  }

  @Test
  void nullSafeFormatStringWithNonNullStringDoesNotAlterString() {
    assertThat(Utils.nullSafeFormatString("test", 4)).isEqualTo("test");
  }

  @Test
  void nullSafeFormatStringWithNonNullStringPadsString() {
    assertThat(Utils.nullSafeFormatString("test", 10)).isEqualTo("test      ");
  }

  @Test
  void nullSafeFormatStringWithNonNullStringTruncatesString() {
    assertThat(Utils.nullSafeFormatString("testing", 4)).isEqualTo("test");
  }

  @Test
  void nullSafeFormatStringWithNullString() {
    assertThat(Utils.nullSafeFormatString(null, 2)).isEqualTo("  ");
  }

  @Test
  void nullSafeToStringWithNonNullObject() {

    assertThat(Utils.nullSafeToString("test")).isEqualTo("test");
    assertThat(Utils.nullSafeToString(" mock  ")).isEqualTo(" mock  ");
    assertThat(Utils.nullSafeToString(true)).isEqualTo("true");
    assertThat(Utils.nullSafeToString(1)).isEqualTo("1");
    assertThat(Utils.nullSafeToString(3.14159)).isEqualTo("3.14159");
  }

  @Test
  void nullSafeToStringWithNullObject() {
    assertThat(Utils.nullSafeToString(null)).isEqualTo(Utils.EMPTY_STRING);
  }

  @Test
  void nullSafeTrimmedStringWithNonNullStrings() {

    assertThat(Utils.nullSafeTrimmedString("test")).isEqualTo("test");
    assertThat(Utils.nullSafeTrimmedString("  test")).isEqualTo("test");
    assertThat(Utils.nullSafeTrimmedString("test  ")).isEqualTo("test");
    assertThat(Utils.nullSafeTrimmedString(" test  ")).isEqualTo("test");
    assertThat(Utils.nullSafeTrimmedString(" m o c k  ")).isEqualTo("m o c k");
  }

  @Test
  void nullSafeTrimmedStringWithNullString() {
    assertThat(Utils.nullSafeTrimmedString(null)).isNotNull().isEmpty();
  }

  @Test
  void requireObjectWithNonNullObject() {
    assertThat(Utils.requireObject("test", "Object is required")).isEqualTo("test");
  }

  @Test
  @SuppressWarnings("all")
  void requireObjectWithNullObject() {

    assertThatIllegalArgumentException()
      .isThrownBy(() -> Utils.requireObject(null, "Object is %s", "required"))
      .withMessage("Object is required")
      .withNoCause();
  }

  @Test
  void requireStateWithState() {
    assertThat(Utils.requireState("test", "No State")).isEqualTo("test");
  }

  @Test
  @SuppressWarnings("all")
  void requireSateWithNoState() {

    assertThatIllegalStateException()
      .isThrownBy(() -> Utils.requireState(null, "%s state present", "No"))
      .withMessage("No state present")
      .withNoCause();
  }

  @Test
  void streamIterable() {

    Iterable<?> mockIterable = mock(Iterable.class);

    Spliterator<?> mockSpliterator = mock(Spliterator.class);

    doReturn(mockSpliterator).when(mockIterable).spliterator();

    Stream<?> stream = Utils.stream(mockIterable);

    assertThat(stream).isNotNull();
    assertThat(stream).isEmpty();

    verify(mockIterable, times(1)).spliterator();
    verifyNoMoreInteractions(mockIterable);
  }

  @Test
  void streamNullIterable() {

    Stream<?> stream = Utils.stream(null);

    assertThat(stream).isNotNull();
    assertThat(stream).isEmpty();
  }

  @Test
  void toSupplierWithValue() {

    assertThat(Utils.toSupplier("test")).isNotNull()
      .extracting(Supplier::get)
      .isEqualTo("test");
  }

  @Test
  void toSupplierWithNullValue() {

    assertThat(Utils.toSupplier(null)).isNotNull()
      .extracting(Supplier::get)
      .isNull();
  }
}
