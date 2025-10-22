import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;

/**
 * Array-based implementation of IndexedUnsortedList.
 * An Iterator with working remove() method is implemented, but
 * ListIterator is unsupported. 
 * 
 * @author Luke Wallack
 *
 * @param <T> type to store
 */
public class IUArrayList<T> implements IndexedUnsortedList<T> {
	private static final int DEFAULT_CAPACITY = 10;
	private static final int NOT_FOUND = -1;
	
	private T[] array;  // Instead of using a LinkedList, IUArrayList uses an array (woah)
	private int rear;
	private int modCount;
	
	/** Creates an empty list with default initial capacity */
	public IUArrayList() {
		this(DEFAULT_CAPACITY);
	}
	
	/** 
	 * Creates an empty list with the given initial capacity
	 * @param initialCapacity
	 */
	@SuppressWarnings("unchecked")
	public IUArrayList(int initialCapacity) {
		array = (T[])(new Object[initialCapacity]);
		rear = 0;
		modCount = 0;
	}
	
	/** Double the capacity of array */
	private void expandCapacity() {
		array = Arrays.copyOf(array, array.length*2);
	}

    /**
     * Inserts a given element at the front (first position) of the list.
     * 
     * @param element to be added
     */
	@Override
	public void addToFront(T element) {
		// First check for adequate array capacity
        if (rear == array.length) {
            expandCapacity();
        }

        // Shift every element forward starting from the last element
        for (int i = (rear-1); i >= 0; i--) {
            array[i+1] = array[i];
        }

        // Insert element at index 0 and update rear
        array[0] = element;
        rear++;
        modCount++;
	}

    /**
     * Inserts given element at the rear (last position) of the list.
     * 
     * @param element to be added
     */
	@Override
	public void addToRear(T element) {
		if (rear == array.length) {
            expandCapacity();
        }

        // Insert element at rear and update rear
        array[rear] = element;
        rear++;
        modCount++;
	}

    /**
     * Inserts given element at the end of the list.
     * 
     * @param element to be added
     */
	@Override
	public void add(T element) {
		this.addToRear(element);
	}

    /**
     * Inserts given element after another element in the list.
     * 
     * @param element to be added
     * @param target element to be added after
     * @throws NoSuchElementException if indexOf(target) returns NOT_FOUND (-1)
     */
	@Override
	public void addAfter(T element, T target) {
        int targetIndex = this.indexOf(target);
        if (targetIndex == NOT_FOUND) {
            throw new NoSuchElementException();
        } else {
            this.add((targetIndex + 1), element);
        }
	}

    /**
     * Inserts a given element in the list at the given index.
     * 
     * @param index where the element should be inserted
     * @param element to be added
     * @throws IndexOutOfBoundsException if index is out of range
     */
	@Override
	public void add(int index, T element) {
        if (index < 0 || index > this.size()) {
            throw new IndexOutOfBoundsException();
        }

        if (rear == array.length) {
            expandCapacity();
        }

        for (int i = (rear-1); i >= index; i--) {
            array[i+1] = array[i];
        }

        // Insert element at given index and update rear
        array[index] = element;
        rear++;
        modCount++;
	}

    /**
     * Removes the first element from the list.
     * 
     * @return the element that was removed
     * @throws NoSuchElementException if list is empty
     */
	@Override
	public T removeFirst() {
        if (this.isEmpty()) {
            throw new NoSuchElementException();
        }
		return (this.remove(0));
	}

    /**
     * Removes the last element from the list.
     * 
     * @return the element that was removed
     * @throws NoSuchElementException if list is empty
     */
	@Override
	public T removeLast() {
        if (this.isEmpty()) {
            throw new NoSuchElementException();
        }
        return (this.remove(rear-1));
	}

    /**
     * Removes a specified element from the list
     * 
     * @param element to be removed
     * @return the removed element
     * @throws NoSuchElementException if element is not in the list
     */
	@Override
	public T remove(T element) {
		int index = indexOf(element);
		if (index == NOT_FOUND) {
			throw new NoSuchElementException();
		}
		
		T retVal = array[index];
		
		rear--;
		//shift elements
		for (int i = index; i < rear; i++) {
			array[i] = array[i+1];
		}
		array[rear] = null;
		modCount++;
		
		return retVal;
	}

    /**
     * Removes an element at the specified index from the list.
     * 
     * @param index element at this position will be removed
     * @return the removed element
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
	@Override
	public T remove(int index) {
        if (index < 0 || index >= this.size()) {
            throw new IndexOutOfBoundsException();
        }

		T retVal = array[index];
        rear--;

        for (int i = index; i < rear; i++) {
            array[i] = array[i+1];
        }
        array[rear] = null;
        modCount++;

		return retVal;
	}
    
    /**
     * Sets the value of an index in the list to a given element.
     * 
     * @param index to be replaced by an element
     * @param element to replace at given index
     * @throws IndexOutOfBoundsException if index is out of range
     */
	@Override
	public void set(int index, T element) {
        if (index < 0 || index >= this.size()) {
            throw new IndexOutOfBoundsException();
        }
        array[index] = element;
        modCount++;
	}

    /**
     * Returns an element in the list at the given index.
     * 
     * @param index to retrieve element from
     * @return an element at the given index
     * @throws IndexOutOfBoundsException if index is out of range
     */
	@Override
	public T get(int index) {
        if (index < 0 || index >= this.size()) {
            throw new IndexOutOfBoundsException();
        }

		T retVal = array[index];
		return retVal;
	}

    /**
     * Returns the index of a given element if it is present in the list,
     * otherwise returns NOT_FOUND (-1)
     * 
     * @param element to locate in the array
     */
	@Override
	public int indexOf(T element) {
		int index = NOT_FOUND;
		
		if (!isEmpty()) {
			int i = 0;
			while (index == NOT_FOUND && i < rear) {
				if (element.equals(array[i])) {
					index = i;
				} else {
					i++;
				}
			}
		}
		
		return index;
	}

    /**
     * Returns the first element in the list, or throws an exception if
     * the list is empty.
     * 
     * @return first element in the list
     * @throws NoSuchElementException when list is empty
     */
	@Override
	public T first() {
		if (isEmpty()) {
            throw new NoSuchElementException();
        }

		return array[0];
	}

    /**
     * Returns the last element in the list, or throws an exception if
     * the list is empty.
     * 
     * @return last element in the list
     * @throws NoSuchElementException when list is empty
     */
	@Override
	public T last() {
		if (isEmpty()) {
            throw new NoSuchElementException();
        }

		return array[rear - 1];
	}

    /**
     * @param target element to look for in the array
     */
	@Override
	public boolean contains(T target) {
		return (indexOf(target) != NOT_FOUND);
	}

    /**
     * Returns true if the list has no elements 
     * 
     * @return true if list contains no elements
     */
	@Override
	public boolean isEmpty() {
		return (rear == 0);
	}

    /**
     * Returns the number of elements present in the list
     * 
     * @return size of the list (how many elements are present)
     */
	@Override
	public int size() {
		return rear;
	}

    /**
     * @return a string formatted as an array "[X, Y, Z]"
     */
    @Override
    public String toString() {
        // TODO: replace returnString with stringbuilder (im lazy right now lets just make this work)
        String returnString = "";
        Iterator<T> it = this.iterator();
        if (!it.hasNext()) {
            return "[]";
        }

        returnString += "[";
        while (it.hasNext()) {
            returnString += it.next();
            if (it.hasNext()) {
                returnString += ", ";
            }
        }
        returnString += "]";

        return returnString;
    }

	@Override
	public Iterator<T> iterator() {
		return new ALIterator();
	}

	@Override
	public ListIterator<T> listIterator() {
		throw new UnsupportedOperationException();
	}

	@Override
	public ListIterator<T> listIterator(int startingIndex) {
		throw new UnsupportedOperationException();
	}

	/** Iterator for IUArrayList */
	private class ALIterator implements Iterator<T> {
		private int nextIndex;
		private int iterModCount;
        private int prevIndex; // Keeps track of the most recently returned element
		
		public ALIterator() {
            prevIndex = -1;
			nextIndex = 0;
			iterModCount = modCount;
		}

        /**
         * Returns a boolean determining whether or not there exists an element in front
         * of the iterator's current position. This value is true if there is an element,
         * and false if there is no next element.
         * 
         * @return true if there exists an element beyond the current iterator index
         * @throws ConcurrentModificationException
         */
		@Override
		public boolean hasNext() {
            failFastCheck();
			return (nextIndex != size());
		}

        /**
         * Advances the position of the iterator's "cursor," returning the
         * next element in the list.
         * 
         * @return next element in the collection
         * @throws NoSuchElementException when the iterator has iterated through every element (hasNext() returns false)
         * @throws ConcurrentModificationException
         */
		@Override
		public T next() {
            failFastCheck();
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            
            T next = get(nextIndex);
            prevIndex = nextIndex;
            nextIndex++;
			return next;
		}
		
        /**
         * Removes the element most recently returned by the iterator. Can only
         * be called once per call to next().
         * 
         * @throws IllegalStateException
         * @throws ConcurrentModificationException
         */
		@Override
		public void remove() {
            failFastCheck();
            if (prevIndex < 0) {
                throw new IllegalStateException();
            }

            IUArrayList.this.remove(prevIndex);
            iterModCount = modCount; // iterModCount = modCount
            // Update nextIndex
            nextIndex--;
            prevIndex = -1;
		}

        /**
         * Defines rules for fail-fast behavior
         * @throws ConcurrentModificationException if the iterator's modification count is not in sync with modCount
         */
        public void failFastCheck() {
            if (modCount != iterModCount) {
                throw new ConcurrentModificationException();
            }
        }
	}
}