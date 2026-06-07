import React from 'react';
import { motion } from 'framer-motion';

export default function ButtonPaw({ children, onClick, variant = 'primary', className = '', ...rest }) {
  const cls = variant === 'primary' ? 'btn-primary'
            : variant === 'ember'   ? 'btn-ember'
            :                          'btn-secondary';
  return (
    <motion.button
      whileHover={{ y: -2 }}
      whileTap={{ scale: 0.96 }}
      className={`${cls} ${className}`}
      onClick={onClick}
      {...rest}
    >
      {children}
    </motion.button>
  );
}
