import React from 'react';
import {
  Box, Card, CardContent, Grid, Typography, Table, TableBody,
  TableCell, TableContainer, TableHead, TableRow, Skeleton,
  Avatar,
} from '@mui/material';
import ShoppingCartIcon from '@mui/icons-material/ShoppingCart';
import AttachMoneyIcon from '@mui/icons-material/AttachMoney';
import PendingIcon from '@mui/icons-material/Pending';
import LocalShippingIcon from '@mui/icons-material/LocalShipping';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell } from 'recharts';
import { useQuery } from '@tanstack/react-query';
import { getAllOrders, getAllProducts } from '../services/api';
import { Order } from '../types';
import OrderStatusBadge from '../components/OrderStatusBadge';
import { useTheme } from '@mui/material/styles';

const STATUS_COLORS: Record<string, string> = {
  NEW: '#6366f1', PAID: '#06b6d4', SHIPPED: '#f59e0b', DELIVERED: '#10b981', CANCELLED: '#ef4444',
};

interface StatCardProps {
  title: string;
  value: string | number;
  icon: React.ReactNode;
  gradient: string;
  subtitle?: string;
}

const StatCard: React.FC<StatCardProps> = ({ title, value, icon, gradient, subtitle }) => (
  <Card sx={{
    background: gradient, color: 'white', position: 'relative', overflow: 'hidden',
    '&:hover': { transform: 'translateY(-4px)', boxShadow: 6 },
    transition: 'all 0.3s ease',
  }}>
    <CardContent>
      <Box display="flex" justifyContent="space-between" alignItems="flex-start">
        <Box>
          <Typography variant="body2" sx={{ opacity: 0.85, fontWeight: 500 }}>{title}</Typography>
          <Typography variant="h4" fontWeight={700} mt={0.5}>{value}</Typography>
          {subtitle && <Typography variant="caption" sx={{ opacity: 0.75 }}>{subtitle}</Typography>}
        </Box>
        <Avatar sx={{ bgcolor: 'rgba(255,255,255,0.2)', width: 52, height: 52 }}>{icon}</Avatar>
      </Box>
    </CardContent>
  </Card>
);

const Dashboard: React.FC = () => {
  const theme = useTheme();
  const { data: orders = [], isLoading } = useQuery({ queryKey: ['orders'], queryFn: getAllOrders });
  const { data: products = [] } = useQuery({ queryKey: ['products'], queryFn: getAllProducts });

  const revenue = orders.filter(o => o.status !== 'CANCELLED').reduce((s, o) => s + o.totalAmount, 0);
  const pending = orders.filter(o => ['NEW', 'PAID'].includes(o.status)).length;
  const delivered = orders.filter(o => o.status === 'DELIVERED').length;

  const chartData = ['NEW', 'PAID', 'SHIPPED', 'DELIVERED', 'CANCELLED'].map(s => ({
    name: s, count: orders.filter(o => o.status === s).length,
  }));

  const recent = [...orders]
    .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
    .slice(0, 5);

  if (isLoading) {
    return (
      <Box>
        <Skeleton variant="rectangular" height={120} sx={{ mb: 2, borderRadius: 2 }} />
        <Skeleton variant="rectangular" height={120} sx={{ mb: 2, borderRadius: 2 }} />
      </Box>
    );
  }

  return (
    <Box>
      <Typography variant="h4" fontWeight={700} mb={3}>Dashboard</Typography>

      <Grid container spacing={3} mb={4}>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Всего заказов"
            value={orders.length}
            icon={<ShoppingCartIcon />}
            gradient="linear-gradient(135deg, #6366f1, #8b5cf6)"
            subtitle={`${products.length} товаров`}
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Выручка"
            value={`${revenue.toLocaleString('ru')} ₽`}
            icon={<AttachMoneyIcon />}
            gradient="linear-gradient(135deg, #10b981, #059669)"
            subtitle="Завершённые заказы"
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="В обработке"
            value={pending}
            icon={<PendingIcon />}
            gradient="linear-gradient(135deg, #f59e0b, #d97706)"
            subtitle="NEW + PAID"
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Доставлено"
            value={delivered}
            icon={<LocalShippingIcon />}
            gradient="linear-gradient(135deg, #06b6d4, #0284c7)"
            subtitle="Завершённые"
          />
        </Grid>
      </Grid>

      <Grid container spacing={3}>
        <Grid item xs={12} md={7}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} mb={2}>Заказы по статусам</Typography>
              <ResponsiveContainer width="100%" height={260}>
                <BarChart data={chartData} barSize={40}>
                  <CartesianGrid strokeDasharray="3 3" stroke={theme.palette.divider} />
                  <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                  <YAxis allowDecimals={false} />
                  <Tooltip />
                  <Bar dataKey="count" radius={[6, 6, 0, 0]}>
                    {chartData.map((entry) => (
                      <Cell key={entry.name} fill={STATUS_COLORS[entry.name] || '#6366f1'} />
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={5}>
          <Card sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} mb={2}>Последние заказы</Typography>
              <TableContainer>
                <Table size="small">
                  <TableHead>
                    <TableRow>
                      <TableCell>ID</TableCell>
                      <TableCell>Сумма</TableCell>
                      <TableCell>Статус</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {recent.length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={3} align="center">
                          <Typography variant="body2" color="text.secondary">Нет заказов</Typography>
                        </TableCell>
                      </TableRow>
                    ) : (
                      recent.map((o: Order) => (
                        <TableRow key={o.id} hover sx={{ cursor: 'pointer' }}>
                          <TableCell>#{o.id}</TableCell>
                          <TableCell>{o.totalAmount.toLocaleString('ru')} ₽</TableCell>
                          <TableCell><OrderStatusBadge status={o.status} /></TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </TableContainer>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
};

export default Dashboard;
