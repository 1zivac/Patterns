import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import Box from '@mui/material/Box';
import Grid from '@mui/material/Grid';
import Card from '@mui/material/Card';
import CardContent from '@mui/material/CardContent';
import Typography from '@mui/material/Typography';
import Button from '@mui/material/Button';
import TextField from '@mui/material/TextField';
import MenuItem from '@mui/material/MenuItem';
import FormControlLabel from '@mui/material/FormControlLabel';
import Checkbox from '@mui/material/Checkbox';
import IconButton from '@mui/material/IconButton';
import Table from '@mui/material/Table';
import TableBody from '@mui/material/TableBody';
import TableCell from '@mui/material/TableCell';
import TableHead from '@mui/material/TableHead';
import TableRow from '@mui/material/TableRow';
import Divider from '@mui/material/Divider';
import CircularProgress from '@mui/material/CircularProgress';
import Alert from '@mui/material/Alert';
import Autocomplete from '@mui/material/Autocomplete';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import { useQuery, useMutation } from '@tanstack/react-query';
import { getAllUsers, getAllProducts, createOrder } from '../../services/api';
import { User, Product, CreateOrderRequest } from '../../types';
import { RootState } from '../../store';

interface CartItem {
  product: Product;
  quantity: number;
}

const DELIVERY_TYPES = ['STANDARD', 'EXPRESS', 'PICKUP'];
const DELIVERY_COSTS: Record<string, number> = {
  STANDARD: 299,
  EXPRESS: 749,
  PICKUP: 0,
};

const CreateOrder: React.FC = () => {
  const navigate = useNavigate();
  const currentUser = useSelector((s: RootState) => s.auth.currentUser);
  const isAdmin = currentUser?.role === 'ADMIN';

  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const [cartItems, setCartItems] = useState<CartItem[]>([]);
  const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);
  const [productQty, setProductQty] = useState(1);
  const [deliveryType, setDeliveryType] = useState('STANDARD');
  const [deliveryAddress, setDeliveryAddress] = useState('');
  const [hasInsurance, setHasInsurance] = useState(false);
  const [hasGiftWrap, setHasGiftWrap] = useState(false);
  const [notes, setNotes] = useState('');
  const [formError, setFormError] = useState('');

  useEffect(() => {
    if (!isAdmin && currentUser) {
      setSelectedUser(currentUser as User);
    }
  }, [isAdmin, currentUser]);

  const { data: users = [], isLoading: usersLoading } = useQuery({
    queryKey: ['users'],
    queryFn: getAllUsers,
    enabled: isAdmin,
  });

  const { data: products = [], isLoading: productsLoading } = useQuery({
    queryKey: ['products'],
    queryFn: getAllProducts,
  });

  const createMutation = useMutation({
    mutationFn: createOrder,
    onSuccess: (order) => {
      navigate(`/orders/${order.id}`);
    },
    onError: (err: Error) => {
      setFormError(err.message);
    },
  });

  const addProduct = () => {
    if (!selectedProduct) return;
    const existing = cartItems.findIndex(
      (i) => i.product.id === selectedProduct.id
    );
    if (existing >= 0) {
      const updated = [...cartItems];
      updated[existing].quantity += productQty;
      setCartItems(updated);
    } else {
      setCartItems([...cartItems, { product: selectedProduct, quantity: productQty }]);
    }
    setSelectedProduct(null);
    setProductQty(1);
  };

  const removeItem = (productId: number) => {
    setCartItems(cartItems.filter((i) => i.product.id !== productId));
  };

  const updateQty = (productId: number, qty: number) => {
    if (qty < 1) return;
    setCartItems(
      cartItems.map((i) =>
        i.product.id === productId ? { ...i, quantity: qty } : i
      )
    );
  };

  const deliveryCost = DELIVERY_COSTS[deliveryType] ?? 0;
  const itemsTotal = cartItems.reduce(
    (sum, i) => sum + i.product.price * i.quantity,
    0
  );
  const insuranceCost = hasInsurance ? itemsTotal * 0.02 : 0;
  const giftWrapCost = hasGiftWrap ? 3.99 : 0;
  const total = itemsTotal + deliveryCost + insuranceCost + giftWrapCost;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');

    if (!selectedUser) {
      setFormError('Выберите покупателя.');
      return;
    }
    if (cartItems.length === 0) {
      setFormError('Добавьте хотя бы один товар.');
      return;
    }
    if (deliveryType !== 'PICKUP' && !deliveryAddress.trim()) {
      setFormError('Укажите адрес доставки.');
      return;
    }

    const payload: CreateOrderRequest = {
      userId: selectedUser.id,
      deliveryType,
      deliveryAddress: deliveryType === 'PICKUP' ? '' : deliveryAddress,
      hasInsurance,
      hasGiftWrap,
      notes,
      items: cartItems.map((i) => ({
        productId: i.product.id,
        quantity: i.quantity,
        unitPrice: i.product.price,
      })),
    };

    createMutation.mutate(payload);
  };

  return (
    <Box>
      {/* Header */}
      <Box display="flex" alignItems="center" gap={2} mb={3}>
        <IconButton onClick={() => navigate('/orders')}>
          <ArrowBackIcon />
        </IconButton>
        <Typography variant="h5" fontWeight={700}>
          Новый заказ
        </Typography>
      </Box>

      {formError && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {formError}
        </Alert>
      )}

      <form onSubmit={handleSubmit}>
        <Grid container spacing={3}>
          {/* Left: Form */}
          <Grid item xs={12} md={8}>
            {/* Customer — admin only */}
            {isAdmin && (
              <Card elevation={2} sx={{ mb: 3 }}>
                <CardContent>
                  <Typography variant="h6" fontWeight={600} mb={2}>
                    Покупатель
                  </Typography>
                  <Autocomplete
                    options={users}
                    loading={usersLoading}
                    getOptionLabel={(u: User) => `${u.name} (${u.email})`}
                    value={selectedUser}
                    onChange={(_, val) => setSelectedUser(val)}
                    renderInput={(params) => (
                      <TextField
                        {...params}
                        label="Выберите покупателя"
                        required
                        InputProps={{
                          ...params.InputProps,
                          endAdornment: (
                            <>
                              {usersLoading ? <CircularProgress size={18} /> : null}
                              {params.InputProps.endAdornment}
                            </>
                          ),
                        }}
                      />
                    )}
                  />
                </CardContent>
              </Card>
            )}

            {/* Products */}
            <Card elevation={2} sx={{ mb: 3 }}>
              <CardContent>
                <Typography variant="h6" fontWeight={600} mb={2}>
                  Товары
                </Typography>
                <Box display="flex" gap={2} alignItems="flex-start" mb={2}>
                  <Autocomplete
                    options={products}
                    loading={productsLoading}
                    getOptionLabel={(p: Product) =>
                      `${p.name} — ${p.price.toLocaleString('ru')} ₽`
                    }
                    value={selectedProduct}
                    onChange={(_, val) => setSelectedProduct(val)}
                    sx={{ flex: 1 }}
                    renderInput={(params) => (
                      <TextField
                        {...params}
                        label="Выберите товар"
                        InputProps={{
                          ...params.InputProps,
                          endAdornment: (
                            <>
                              {productsLoading ? <CircularProgress size={18} /> : null}
                              {params.InputProps.endAdornment}
                            </>
                          ),
                        }}
                      />
                    )}
                  />
                  <TextField
                    label="Кол-во"
                    type="number"
                    value={productQty}
                    onChange={(e) =>
                      setProductQty(Math.max(1, Number(e.target.value)))
                    }
                    sx={{ width: 90 }}
                    inputProps={{ min: 1 }}
                  />
                  <Button
                    variant="outlined"
                    startIcon={<AddIcon />}
                    onClick={addProduct}
                    disabled={!selectedProduct}
                    sx={{ mt: 0.5 }}
                  >
                    Добавить
                  </Button>
                </Box>

                {cartItems.length > 0 && (
                  <Table size="small">
                    <TableHead>
                      <TableRow sx={{ backgroundColor: 'grey.100' }}>
                        <TableCell>Товар</TableCell>
                        <TableCell align="center">Кол-во</TableCell>
                        <TableCell align="right">Цена</TableCell>
                        <TableCell align="right">Сумма</TableCell>
                        <TableCell />
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {cartItems.map((item) => (
                        <TableRow key={item.product.id}>
                          <TableCell>{item.product.name}</TableCell>
                          <TableCell align="center">
                            <TextField
                              type="number"
                              value={item.quantity}
                              onChange={(e) =>
                                updateQty(item.product.id, Number(e.target.value))
                              }
                              size="small"
                              sx={{ width: 60 }}
                              inputProps={{ min: 1 }}
                            />
                          </TableCell>
                          <TableCell align="right">
                            {item.product.price.toLocaleString('ru')} ₽
                          </TableCell>
                          <TableCell align="right">
                            {(item.product.price * item.quantity).toLocaleString('ru')} ₽
                          </TableCell>
                          <TableCell>
                            <IconButton
                              size="small"
                              color="error"
                              onClick={() => removeItem(item.product.id)}
                            >
                              <DeleteIcon fontSize="small" />
                            </IconButton>
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                )}
                {cartItems.length === 0 && (
                  <Typography variant="body2" color="text.secondary" textAlign="center" py={2}>
                    Товары не добавлены
                  </Typography>
                )}
              </CardContent>
            </Card>

            {/* Delivery */}
            <Card elevation={2} sx={{ mb: 3 }}>
              <CardContent>
                <Typography variant="h6" fontWeight={600} mb={2}>
                  Доставка
                </Typography>
                <Grid container spacing={2}>
                  <Grid item xs={12} sm={4}>
                    <TextField
                      select
                      label="Тип доставки"
                      value={deliveryType}
                      onChange={(e) => setDeliveryType(e.target.value)}
                      fullWidth
                    >
                      <MenuItem value="STANDARD">Стандартная (299 ₽)</MenuItem>
                      <MenuItem value="EXPRESS">Экспресс (749 ₽)</MenuItem>
                      <MenuItem value="PICKUP">Самовывоз (бесплатно)</MenuItem>
                    </TextField>
                  </Grid>
                  {deliveryType !== 'PICKUP' && (
                    <Grid item xs={12} sm={8}>
                      <TextField
                        label="Адрес доставки"
                        value={deliveryAddress}
                        onChange={(e) => setDeliveryAddress(e.target.value)}
                        fullWidth
                        required={deliveryType !== 'PICKUP'}
                        placeholder="Город, улица, дом"
                      />
                    </Grid>
                  )}
                </Grid>
              </CardContent>
            </Card>

            {/* Options */}
            <Card elevation={2} sx={{ mb: 3 }}>
              <CardContent>
                <Typography variant="h6" fontWeight={600} mb={2}>
                  Дополнительно
                </Typography>
                <Box display="flex" gap={3} flexWrap="wrap">
                  <FormControlLabel
                    control={
                      <Checkbox
                        checked={hasInsurance}
                        onChange={(e) => setHasInsurance(e.target.checked)}
                      />
                    }
                    label="Страхование (+2% от суммы товаров)"
                  />
                  <FormControlLabel
                    control={
                      <Checkbox
                        checked={hasGiftWrap}
                        onChange={(e) => setHasGiftWrap(e.target.checked)}
                      />
                    }
                    label="Подарочная упаковка (+199 ₽)"
                  />
                </Box>
                <TextField
                  label="Примечания к заказу"
                  value={notes}
                  onChange={(e) => setNotes(e.target.value)}
                  fullWidth
                  multiline
                  rows={3}
                  sx={{ mt: 2 }}
                  placeholder="Особые пожелания..."
                />
              </CardContent>
            </Card>
          </Grid>

          {/* Right: Summary */}
          <Grid item xs={12} md={4}>
            <Card elevation={2} sx={{ position: { md: 'sticky' }, top: { md: 88 } }}>
              <CardContent>
                <Typography variant="h6" fontWeight={600} mb={2}>
                  Итого
                </Typography>

                {cartItems.map((item) => (
                  <Box key={item.product.id} display="flex" justifyContent="space-between" mb={0.5}>
                    <Typography variant="body2">
                      {item.product.name} x{item.quantity}
                    </Typography>
                    <Typography variant="body2">
                      {(item.product.price * item.quantity).toLocaleString('ru')} ₽
                    </Typography>
                  </Box>
                ))}

                {cartItems.length === 0 && (
                  <Typography variant="body2" color="text.secondary" textAlign="center" mb={1}>
                    Нет товаров
                  </Typography>
                )}

                <Divider sx={{ my: 1.5 }} />

                <Box display="flex" justifyContent="space-between" mb={0.5}>
                  <Typography variant="body2" color="text.secondary">Товары</Typography>
                  <Typography variant="body2">{itemsTotal.toLocaleString('ru')} ₽</Typography>
                </Box>
                <Box display="flex" justifyContent="space-between" mb={0.5}>
                  <Typography variant="body2" color="text.secondary">Доставка</Typography>
                  <Typography variant="body2">{deliveryCost.toLocaleString('ru')} ₽</Typography>
                </Box>
                {hasInsurance && (
                  <Box display="flex" justifyContent="space-between" mb={0.5}>
                    <Typography variant="body2" color="text.secondary">Страхование (2%)</Typography>
                    <Typography variant="body2">{insuranceCost.toLocaleString('ru')} ₽</Typography>
                  </Box>
                )}
                {hasGiftWrap && (
                  <Box display="flex" justifyContent="space-between" mb={0.5}>
                    <Typography variant="body2" color="text.secondary">Упаковка</Typography>
                    <Typography variant="body2">199 ₽</Typography>
                  </Box>
                )}

                <Divider sx={{ my: 1.5 }} />

                <Box display="flex" justifyContent="space-between" mb={3}>
                  <Typography variant="h6" fontWeight={700}>Итого</Typography>
                  <Typography variant="h6" fontWeight={700} color="primary">
                    {total.toLocaleString('ru')} ₽
                  </Typography>
                </Box>

                <Button
                  type="submit"
                  variant="contained"
                  fullWidth
                  size="large"
                  disabled={createMutation.isPending}
                  startIcon={createMutation.isPending ? <CircularProgress size={18} color="inherit" /> : undefined}
                >
                  {createMutation.isPending ? 'Оформление...' : 'Оформить заказ'}
                </Button>
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      </form>
    </Box>
  );
};

export default CreateOrder;
