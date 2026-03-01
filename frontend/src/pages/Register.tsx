import React, { useState } from 'react';
import { useNavigate, Link as RouterLink } from 'react-router-dom';
import {
  Box, Card, CardContent, TextField, Button, Typography,
  Alert, Link, Divider, InputAdornment, IconButton,
} from '@mui/material';
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import VisibilityIcon from '@mui/icons-material/Visibility';
import VisibilityOffIcon from '@mui/icons-material/VisibilityOff';
import { useMutation } from '@tanstack/react-query';
import { useDispatch } from 'react-redux';
import { register } from '../services/api';
import { setUser } from '../store/authSlice';

const Register: React.FC = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();

  const [form, setForm] = useState({
    name: '', email: '', phone: '', address: '', password: '', confirm: '',
  });
  const [showPassword, setShowPassword] = useState(false);
  const [validationError, setValidationError] = useState('');

  const set = (field: string) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm(f => ({ ...f, [field]: e.target.value }));

  const mutation = useMutation({
    mutationFn: () => register({
      name: form.name,
      email: form.email,
      password: form.password,
      phone: form.phone,
      address: form.address,
    }),
    onSuccess: (user) => {
      dispatch(setUser(user));
      navigate('/');
    },
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setValidationError('');
    if (!form.name.trim()) { setValidationError('Введите имя'); return; }
    if (!form.email.trim()) { setValidationError('Введите email'); return; }
    if (form.password.length < 6) { setValidationError('Пароль минимум 6 символов'); return; }
    if (form.password !== form.confirm) { setValidationError('Пароли не совпадают'); return; }
    mutation.mutate();
  };

  const errorMsg = validationError || (mutation.isError ? (mutation.error as Error).message : '');

  return (
    <Box sx={{
      minHeight: '100vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      bgcolor: 'background.default',
      py: 4,
    }}>
      <Card sx={{ width: 440, p: 2 }}>
        <CardContent>
          <Box textAlign="center" mb={3}>
            <PersonAddIcon sx={{ fontSize: 48, color: 'primary.main', mb: 1 }} />
            <Typography variant="h5" fontWeight={700}>Регистрация</Typography>
            <Typography variant="body2" color="text.secondary">Создайте аккаунт покупателя</Typography>
          </Box>

          {errorMsg && <Alert severity="error" sx={{ mb: 2 }}>{errorMsg}</Alert>}

          <Box component="form" onSubmit={handleSubmit} display="flex" flexDirection="column" gap={2}>
            <TextField
              label="Полное имя *"
              value={form.name}
              onChange={set('name')}
              fullWidth
              autoFocus
            />
            <TextField
              label="Email *"
              type="email"
              value={form.email}
              onChange={set('email')}
              fullWidth
            />
            <TextField
              label="Телефон"
              value={form.phone}
              onChange={set('phone')}
              placeholder="+7 900 000-00-00"
              fullWidth
            />
            <TextField
              label="Адрес доставки"
              value={form.address}
              onChange={set('address')}
              placeholder="Город, улица, дом"
              fullWidth
            />
            <TextField
              label="Пароль *"
              type={showPassword ? 'text' : 'password'}
              value={form.password}
              onChange={set('password')}
              fullWidth
              InputProps={{
                endAdornment: (
                  <InputAdornment position="end">
                    <IconButton onClick={() => setShowPassword(v => !v)} edge="end">
                      {showPassword ? <VisibilityOffIcon /> : <VisibilityIcon />}
                    </IconButton>
                  </InputAdornment>
                ),
              }}
              helperText="Минимум 6 символов"
            />
            <TextField
              label="Подтвердите пароль *"
              type={showPassword ? 'text' : 'password'}
              value={form.confirm}
              onChange={set('confirm')}
              fullWidth
              error={form.confirm.length > 0 && form.password !== form.confirm}
              helperText={form.confirm.length > 0 && form.password !== form.confirm ? 'Пароли не совпадают' : ''}
            />
            <Button
              type="submit"
              variant="contained"
              size="large"
              fullWidth
              disabled={mutation.isPending}
            >
              {mutation.isPending ? 'Создание аккаунта...' : 'Зарегистрироваться'}
            </Button>
          </Box>

          <Divider sx={{ my: 3 }} />
          <Typography variant="body2" textAlign="center" color="text.secondary">
            Уже есть аккаунт?{' '}
            <Link component={RouterLink} to="/login" fontWeight={600}>
              Войти
            </Link>
          </Typography>
        </CardContent>
      </Card>
    </Box>
  );
};

export default Register;
