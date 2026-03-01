import React, { useState } from 'react';
import Dialog from '@mui/material/Dialog';
import DialogTitle from '@mui/material/DialogTitle';
import DialogContent from '@mui/material/DialogContent';
import DialogActions from '@mui/material/DialogActions';
import Button from '@mui/material/Button';
import TextField from '@mui/material/TextField';
import MenuItem from '@mui/material/MenuItem';
import Alert from '@mui/material/Alert';
import CircularProgress from '@mui/material/CircularProgress';
import Box from '@mui/material/Box';
import { useMutation } from '@tanstack/react-query';
import { Order, Payment } from '../types';
import { processPayment } from '../services/api';

interface Props {
  open: boolean;
  onClose: () => void;
  order: Order;
  onSuccess: (payment: Payment) => void;
}

const paymentTypes = ['STRIPE', 'PAYPAL', 'CASH'];

const PaymentForm: React.FC<Props> = ({ open, onClose, order, onSuccess }) => {
  const [paymentType, setPaymentType] = useState('STRIPE');

  const mutation = useMutation({
    mutationFn: () =>
      processPayment({
        orderId: order.id,
        paymentType,
        amount: order.totalAmount,
      }),
    onSuccess: (payment) => {
      onSuccess(payment);
      onClose();
    },
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    mutation.mutate();
  };

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>Оплата заказа #{order.id}</DialogTitle>
      <form onSubmit={handleSubmit}>
        <DialogContent>
          {mutation.isError && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {(mutation.error as Error).message}
            </Alert>
          )}
          {mutation.isSuccess && (
            <Alert severity="success" sx={{ mb: 2 }}>Оплата прошла успешно!</Alert>
          )}

          <TextField
            select
            label="Способ оплаты"
            value={paymentType}
            onChange={(e) => setPaymentType(e.target.value)}
            fullWidth
            margin="normal"
            required
          >
            <MenuItem value="STRIPE">Банковская карта (Stripe)</MenuItem>
            <MenuItem value="PAYPAL">PayPal</MenuItem>
            <MenuItem value="CASH">Наличные при получении</MenuItem>
          </TextField>

          <TextField
            label="Сумма к оплате"
            value={`${order.totalAmount.toLocaleString('ru')} ₽`}
            fullWidth
            margin="normal"
            InputProps={{ readOnly: true }}
            helperText="Сумма рассчитана на основе заказа"
          />
        </DialogContent>

        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={onClose} disabled={mutation.isPending}>
            Отмена
          </Button>
          <Button
            type="submit"
            variant="contained"
            color="success"
            disabled={mutation.isPending}
            startIcon={mutation.isPending ? <CircularProgress size={16} color="inherit" /> : undefined}
          >
            {mutation.isPending ? 'Обработка...' : 'Оплатить'}
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  );
};

export default PaymentForm;
