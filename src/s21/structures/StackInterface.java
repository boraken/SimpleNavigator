package s21.structures;

/**
 * LIFO stack contract.
 *
 * @param <T> element type
 */
public interface StackInterface<T> {

  /**
   * Pushes an element onto the top of the stack.
   *
   * @param value the value to push
   */
  void push(T value);

  /**
   * Removes and returns the top element.
   *
   * @return the top element
   * @throws java.util.NoSuchElementException if the stack is empty
   */
  T pop();

  /**
   * Returns the top element without removing it.
   *
   * @return the top element
   * @throws java.util.NoSuchElementException if the stack is empty
   */
  T top();

  /**
   * Returns whether the stack is empty.
   *
   * @return {@code true} if the stack contains no elements
   */
  boolean isEmpty();

  /**
   * Returns the number of elements.
   *
   * @return element count
   */
  int size();
}
