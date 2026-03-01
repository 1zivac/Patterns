import React, { useState } from 'react';
import { useNavigate, Link as RouterLink } from 'react-router-dom';
import { Box, Card, CardContent, TextField, Button, Typography, Alert, Divider, Chip, Link } from '@mui/material';
import LockIcon from '@mui/icons-material/Lock';
import { useMutation } from '@tanstack/react-query';
import { useDispatch } from 'react-redux';
import { login } from '../services/api';
import { setUser } from '../store/authSlice';

const Login: React.FC = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  const loginMutation = useMutation({
    mutationFn: () => login(email, password),
    onSuccess: (user) => {
      dispatch(setUser(user));
      navigate('/');
    },
  });

  return (
    <Box sx={{
      minHeight: '100vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      bgcolor: 'background.default',
    }}>
      <Card sx={{ width: 400, p: 2 }}>
        <CardContent>
          <Box textAlign="center" mb={3}>
            <LockIcon sx={{ fontSize: 48, color: 'primary.main', mb: 1 }} />
            <Typography variant="h5" fontWeight={700}>Вход в систему</Typography>
            <Typography variant="body2" color="text.secondary">Система управления заказами</Typography>
          </Box>

          {loginMutation.isError && (
            <Alert severity="error" sx={{ mb: 2 }}>
              Неверный email или пароль
            </Alert>
          )}

          <Box component="form" onSubmit={(e) => { e.preventDefault(); loginMutation.mutate(); }} display="flex" flexDirection="column" gap={2}>
            <TextField label="Email" type="email" value={email} onChange={e => setEmail(e.target.value)} fullWidth required autoFocus />
            <TextField label="Пароль" type="password" value={password} onChange={e => setPassword(e.target.value)} fullWidth required />
            <Button type="submit" variant="contained" size="large" fullWidth disabled={loginMutation.isPending}>
              {loginMutation.isPending ? 'Вход...' : 'Войти'}
            </Button>
          </Box>

          <Divider sx={{ my: 2 }} />
          <Typography variant="body2" textAlign="center" color="text.secondary" mb={2}>
            Нет аккаунта?{' '}
            <Link component={RouterLink} to="/register" fontWeight={600}>
              Зарегистрироваться
            </Link>
          </Typography>

          <Divider sx={{ mb: 2 }}><Chip label="Демо доступы" size="small" /></Divider>
          <Box sx={{ bgcolor: 'action.hover', borderRadius: 2, p: 2 }}>
            <Typography variant="caption" display="block" fontWeight={700} mb={1}>👤 Администратор</Typography>
            <Typography variant="caption" display="block" color="text.secondary">alexey@example.com / admin123</Typography>
            <Typography variant="caption" display="block" fontWeight={700} mt={1.5} mb={1}>🛒 Клиент</Typography>
            <Typography variant="caption" display="block" color="text.secondary">maria@example.com / 123456</Typography>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
};

export default Login;
