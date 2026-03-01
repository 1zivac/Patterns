import React from 'react';
import { Chip } from '@mui/material';
import { OrderStatus } from '../types';

const CONFIG: Record<OrderStatus, { label: string; color: 'default' | 'info' | 'warning' | 'success' | 'error'; icon: string }> = {
  NEW:       { label: 'Новый',     color: 'default',  icon: '🆕' },
  PAID:      { label: 'Оплачен',   color: 'info',     icon: '💳' },
  SHIPPED:   { label: 'В пути',    color: 'warning',  icon: '🚚' },
  DELIVERED: { label: 'Доставлен', color: 'success',  icon: '✅' },
  CANCELLED: { label: 'Отменён',   color: 'error',    icon: '❌' },
};

interface Props { status: OrderStatus; }

const OrderStatusBadge: React.FC<Props> = ({ status }) => {
  const cfg = CONFIG[status] ?? { label: status, color: 'default' as const, icon: '•' };
  return (
    <Chip
      label={`${cfg.icon} ${cfg.label}`}
      color={cfg.color}
      size="small"
      sx={{ fontWeight: 600 }}
    />
  );
};

export default OrderStatusBadge;
