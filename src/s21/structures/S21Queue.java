package s21.structures;

import java.util.NoSuchElementException;

/**
 * Singly-linked-list queue (FIFO). Head and tail references give O(1) enqueue and dequeue.
 *
 * @param <T> element type
 */
public class S21Queue<T> implements QueueInterface<T> {

  private static class Node<T> {
    private final T value;
    private Node<T> next; // Mutable: relinked when a new tail is appended.

    private Node(T value) {
      this.value = value;
      this.next = null;
    }
  }

  /** Dequeue end; {@code null} when empty. */
  private Node<T> head;

  /** Enqueue end; {@code null} when empty. */
  private Node<T> tail;

  private int size;

  /** Creates an empty queue. */
  public S21Queue() {
    this.head = null;
    this.tail = null;
    this.size = 0;
  }

  /**
   * Static factory equivalent to the constructor; mirrors the {@code queue()} operation
   * required by the assignment spec.
   *
   * @param <T> element type
   * @return a new empty queue
   */
  public static <T> S21Queue<T> queue() {
    return new S21Queue<>();
  }

  @Override
  public void push(T value) {
    Node<T> node = new Node<>(value);
    if (isEmpty()) {
      head = node;
    } else {
      tail.next = node;
    }
    tail = node;
    size++;
  }

  @Override
  public T pop() {
    T value = front(); // front() handles the empty-queue check.
    head = head.next;
    if (head == null) {
      tail = null; // Drop the stale tail reference when the queue becomes empty.
    }
    size--;
    return value;
  }

  @Override
  public T front() {
    if (isEmpty()) {
      throw new NoSuchElementException("Очередь пуста: нечего возвращать");
    }
    return head.value;
  }

  @Override
  public T back() {
    if (isEmpty()) {
      throw new NoSuchElementException("Очередь пуста: нечего возвращать");
    }
    return tail.value;
  }

  @Override
  public boolean isEmpty() {
    return size == 0;
  }

  @Override
  public int size() {
    return size;
  }
}
