export interface HistoryStack<T> {
  past: T[];
  present: T;
  future: T[];
}

export function createHistory<T>(initial: T): HistoryStack<T> {
  return {
    past: [],
    present: initial,
    future: []
  };
}

export function pushHistoryState<T>(stack: HistoryStack<T>, next: T, maxDepth = 50): HistoryStack<T> {
  const nextPast = [...stack.past, stack.present];
  if (nextPast.length > maxDepth) {
    nextPast.shift();
  }
  return {
    past: nextPast,
    present: next,
    future: []
  };
}

export function undoHistory<T>(stack: HistoryStack<T>): HistoryStack<T> {
  if (stack.past.length === 0) return stack;
  const previous = stack.past[stack.past.length - 1]!;
  return {
    past: stack.past.slice(0, -1),
    present: previous,
    future: [stack.present, ...stack.future]
  };
}

export function redoHistory<T>(stack: HistoryStack<T>): HistoryStack<T> {
  if (stack.future.length === 0) return stack;
  const [next, ...rest] = stack.future;
  return {
    past: [...stack.past, stack.present],
    present: next!,
    future: rest
  };
}
