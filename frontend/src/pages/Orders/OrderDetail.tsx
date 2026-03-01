import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Box, Grid, Card, CardContent, Typography, Button, Chip,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Divider, Avatar, CircularProgress, Alert,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSelector } from 'react-redux';
import { getOrderById, updateOrderStatus } from '../../services/api';
import OrderStatusBadge from '../../components/OrderStatusBadge';
import OrderTracker from '../../components/OrderTracker';
import PaymentForm from '../../components/PaymentForm';
import type { RootState } from '../../store';

const ACTION_MAP: Record<string, { label: string; action: string; color: 'success' | 'info' | 'primary' | 'error' }> = {
  NEW:     { label: 'Отметить как оплаченный', action: 'PAY',     color: 'success' },
  PAID:    { label: 'Отправить',               action: 'SHIP',    color: 'info' },
  SHIPPED: { label: 'Подтвердить доставку',    action: 'DELIVER', color: 'primary' },
};

const OrderDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const [paymentOpen, setPaymentOpen] = useState(false);
  const { currentUser } = useSelector((state: RootState) => state.auth);
  const isAdmin = currentUser?.role === 'ADMIN';

  const { data: order, isLoading, error } = useQuery({
    queryKey: ['order', id],
    queryFn: () => getOrderById(Number(id)),
    enabled: !isNaN(Number(id)),
  });

  const statusMutation = useMutation({
    mutationFn: ({ action }: { action: string }) =>
      updateOrderStatus(Number(id), action),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['order', id] });
      qc.invalidateQueries({ queryKey: ['orders'] });
    },
  });

  const cancelMutation = useMutation({
    mutationFn: () => updateOrderStatus(Number(id), 'CANCEL'),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['order', id] });
      qc.invalidateQueries({ queryKey: ['orders'] });
    },
  });

  if (isLoading) {
    return (
      <Box display="flex" justifyContent="center" mt={8}>
        <CircularProgress />
      </Box>
    );
  }

  if (error || !order) {
    return <Alert severity="error">Заказ не найден</Alert>;
  }

  const nextAction = ACTION_MAP[order.status];

  return (
    <Box>
      <Box display="flex" alignItems="center" gap={2} mb={3}>
        <Button startIcon={<ArrowBackIcon />} onClick={() => navigate('/orders')} variant="outlined" size="small">
          Назад
        </Button>
        <Typography variant="h5" fontWeight={700}>Заказ #{order.id}</Typography>
        <OrderStatusBadge status={order.status} />
      </Box>

      <Grid container spacing={3}>
        {/* Left column */}
        <Grid item xs={12} md={8}>
          {/* Order Tracker */}
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} mb={2}>Отслеживание заказа</Typography>
              <OrderTracker order={order} />
            </CardContent>
          </Card>

          {/* Items */}
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} mb={2}>Товары</Typography>
              <TableContainer>
                <Table size="small">
                  <TableHead>
                    <TableRow sx={{ bgcolor: 'action.hover' }}>
                      <TableCell>Товар</TableCell>
                      <TableCell align="right">Цена</TableCell>
                      <TableCell align="right">Кол-во</TableCell>
                      <TableCell align="right">Итого</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {order.items && order.items.length > 0 ? (
                      order.items.map(item => (
                        <TableRow key={item.id} hover>
                          <TableCell>
                            <Box display="flex" alignItems="center" gap={1}>
                              <Avatar variant="rounded" sx={{ width: 36, height: 36, bgcolor: 'primary.light' }}>
                                #{item.productId}
                              </Avatar>
                              <Typography variant="body2">Товар #{item.productId}</Typography>
                            </Box>
                          </TableCell>
                          <TableCell align="right">{item.unitPrice.toLocaleString('ru')} ₽</TableCell>
                          <TableCell align="right">{item.quantity}</TableCell>
                          <TableCell align="right" sx={{ fontWeight: 600 }}>
                            {(item.unitPrice * item.quantity).toLocaleString('ru')} ₽
                          </TableCell>
                        </TableRow>
                      ))
                    ) : (
                      <TableRow>
                        <TableCell colSpan={4} align="center">
                          <Typography variant="body2" color="text.secondary">Нет товаров</Typography>
                        </TableCell>
                      </TableRow>
                    )}
                  </TableBody>
                </Table>
              </TableContainer>
            </CardContent>
          </Card>
        </Grid>

        {/* Right column */}
        <Grid item xs={12} md={4}>
          {/* Summary */}
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} mb={2}>Итого</Typography>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography color="text.secondary">Доставка</Typography>
                <Typography>{order.deliveryCost.toLocaleString('ru')} ₽</Typography>
              </Box>
              {order.hasInsurance && (
                <Box display="flex" justifyContent="space-between" mb={1}>
                  <Typography color="text.secondary">Страховка</Typography>
                  <Chip label="Есть" size="small" color="info" />
                </Box>
              )}
              {order.hasGiftWrap && (
                <Box display="flex" justifyContent="space-between" mb={1}>
                  <Typography color="text.secondary">Подарочная упаковка</Typography>
                  <Chip label="Есть" size="small" color="secondary" />
                </Box>
              )}
              <Divider sx={{ my: 1 }} />
              <Box display="flex" justifyContent="space-between">
                <Typography fontWeight={700}>Итого</Typography>
                <Typography fontWeight={700} color="primary.main" variant="h6">
                  {order.totalAmount.toLocaleString('ru')} ₽
                </Typography>
              </Box>
            </CardContent>
          </Card>

          {/* Delivery info */}
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} mb={1}>Доставка</Typography>
              <Chip label={order.deliveryType} size="small" sx={{ mb: 1 }} />
              {order.deliveryAddress && (
                <Typography variant="body2" color="text.secondary">{order.deliveryAddress}</Typography>
              )}
              {order.notes && (
                <Typography variant="body2" color="text.secondary" mt={1}>
                  Заметки: {order.notes}
                </Typography>
              )}
            </CardContent>
          </Card>

          {/* Order info */}
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} mb={1}>Информация</Typography>
              <Box display="flex" justifyContent="space-between" mb={0.5}>
                <Typography variant="body2" color="text.secondary">ID клиента</Typography>
                <Typography variant="body2" fontWeight={600}>#{order.userId}</Typography>
              </Box>
              <Box display="flex" justifyContent="space-between">
                <Typography variant="body2" color="text.secondary">Создан</Typography>
                <Typography variant="body2" fontWeight={600}>
                  {new Date(order.createdAt).toLocaleDateString('ru')}
                </Typography>
              </Box>
            </CardContent>
          </Card>

          {/* Admin actions */}
          {isAdmin && nextAction && (
            <Card sx={{ mb: 2 }}>
              <CardContent>
                <Typography variant="h6" fontWeight={600} mb={2}>Действия</Typography>
                <Button
                  fullWidth
                  variant="contained"
                  color={nextAction.color}
                  onClick={() => statusMutation.mutate({ action: nextAction.action })}
                  disabled={statusMutation.isPending}
                  sx={{ mb: 1 }}
                >
                  {statusMutation.isPending ? <CircularProgress size={20} color="inherit" /> : nextAction.label}
                </Button>
                {order.status !== 'CANCELLED' && order.status !== 'DELIVERED' && (
                  <Button
                    fullWidth
                    variant="outlined"
                    color="error"
                    onClick={() => cancelMutation.mutate()}
                    disabled={cancelMutation.isPending}
                  >
                    {cancelMutation.isPending ? <CircularProgress size={20} /> : 'Отменить заказ'}
                  </Button>
                )}
                {statusMutation.isError && (
                  <Alert severity="error" sx={{ mt: 1 }}>
                    {(statusMutation.error as Error).message}
                  </Alert>
                )}
              </CardContent>
            </Card>
          )}

          {/* Customer payment */}
          {!isAdmin && order.status === 'NEW' && (
            <Card sx={{ mb: 2, border: '1px solid', borderColor: 'success.light' }}>
              <CardContent>
                <Typography variant="h6" fontWeight={600} mb={2}>Оплата заказа</Typography>
                <Typography variant="body2" color="text.secondary" mb={2}>
                  Сумма к оплате: <strong>{order.totalAmount.toLocaleString('ru')} ₽</strong>
                </Typography>
                <Button
                  fullWidth
                  variant="contained"
                  color="success"
                  onClick={() => setPaymentOpen(true)}
                >
                  Оплатить заказ
                </Button>
              </CardContent>
            </Card>
          )}
        </Grid>
      </Grid>

      <PaymentForm
        open={paymentOpen}
        onClose={() => setPaymentOpen(false)}
        order={order}
        onSuccess={() => {
          setPaymentOpen(false);
          qc.invalidateQueries({ queryKey: ['order', id] });
        }}
      />
    </Box>
  );
};

export default OrderDetail;
