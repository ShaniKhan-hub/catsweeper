import { useCallback, useRef } from 'react';

/**
 * Cross-platform long press detector. Calls onLongPress after `delay` ms
 * unless the user releases or moves > 8px. Distinguishes from short tap so
 * the click handler can also be wired up.
 */
export default function useLongPress({ onLongPress, onClick, onContextMenu, delay = 380 }) {
  const timer = useRef(null);
  const longTriggered = useRef(false);
  const start = useRef({ x: 0, y: 0 });

  const clear = () => { if (timer.current) { clearTimeout(timer.current); timer.current = null; } };

  const onPointerDown = useCallback((e) => {
    if (e.pointerType === 'mouse' && e.button !== 0) return;
    longTriggered.current = false;
    start.current = { x: e.clientX, y: e.clientY };
    timer.current = setTimeout(() => {
      longTriggered.current = true;
      onLongPress?.(e);
    }, delay);
  }, [onLongPress, delay]);

  const onPointerMove = useCallback((e) => {
    if (!timer.current) return;
    const dx = Math.abs(e.clientX - start.current.x);
    const dy = Math.abs(e.clientY - start.current.y);
    if (dx > 8 || dy > 8) clear();
  }, []);

  const onPointerUp = useCallback((e) => {
    clear();
    if (!longTriggered.current) onClick?.(e);
  }, [onClick]);

  const onPointerLeave = useCallback(() => clear(), []);

  const onContextMenuHandler = useCallback((e) => {
    e.preventDefault();
    onContextMenu?.(e);
  }, [onContextMenu]);

  return {
    onPointerDown,
    onPointerMove,
    onPointerUp,
    onPointerLeave,
    onPointerCancel: onPointerLeave,
    onContextMenu: onContextMenuHandler
  };
}
