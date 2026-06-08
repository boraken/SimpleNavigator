package s21.structures;

/**
 * FIFO queue contract.
 *
 * @param <T> element type
 */
public interface QueueInterface<T> {

  /**
   * Adds an element to the back of the queue.
   *
   * @param value the value to add
   */
  void push(T value);

  /**
   * Removes and returns the front element.
   *
   * @return the front element
   * @throws java.util.NoSuchElementException if the queue is empty
   */
  T pop();

  /**
   * Returns the front element without removing it.
   *
   * @return the front element
   * @throws java.util.NoSuchElementException if the queue is empty
   */
  T front();

  /**
   * Returns the back element without removing it.
   *
   * @return the back element
   * @throws java.util.NoSuchElementException if the queue is empty
   */
  T back();

  /**
   * Returns whether the queue is empty.
   *
   * @return {@code true} if the queue contains no elements
   */
  boolean isEmpty();

  /**
   * Returns the number of elements.
   *
   * @return element count
   */
  int size();
}
