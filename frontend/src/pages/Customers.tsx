import React, { useState } from 'react';
import {
  Box, Button, Dialog, DialogActions, DialogContent, DialogTitle,
  IconButton, Paper, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, TextField, Typography, CircularProgress,
} from '@mui/material';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import AddIcon from '@mui/icons-material/Add';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getAllUsers, createUser, updateUser } from '../services/api';
import { User } from '../types';
import { useNavigate } from 'react-router-dom';

const emptyUser: Omit<User, 'id' | 'createdAt'> = {
  name: '', email: '', phone: '', address: '',
};

const Customers: React.FC = () => {
  const qc = useQueryClient();
  const navigate = useNavigate();
  const [dialogOpen, setDialogOpen]   = useState(false);
  const [editUser,   setEditUser]     = useState<User | null>(null);
  const [form, setForm]               = useState(emptyUser);

  const { data: users = [], isLoading } = useQuery({
    queryKey: ['users'],
    queryFn: getAllUsers,
    refetchOnMount: 'always',
  });

  const saveMutation = useMutation({
    mutationFn: (u: Partial<User>) =>
      editUser ? updateUser(editUser.id, u) : createUser(u as Omit<User, 'id' | 'createdAt'>),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['users'] }); closeDialog(); },
  });

  const openNew  = () => { setEditUser(null); setForm(emptyUser); setDialogOpen(true); };
  const openEdit = (u: User) => {
    setEditUser(u);
    setForm({ name: u.name, email: u.email, phone: u.phone, address: u.address });
    setDialogOpen(true);
  };
  const closeDialog = () => { setDialogOpen(false); setEditUser(null); };

  const handleSave = () => saveMutation.mutate(form);

  if (isLoading) return <Box display="flex" justifyContent="center" mt={4}><CircularProgress /></Box>;

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <Typography variant="h5" fontWeight={600}>Покупатели</Typography>
        <Button variant="contained" startIcon={<AddIcon />} onClick={openNew}>
          Добавить покупателя
        </Button>
      </Box>

      <TableContainer component={Paper}>
        <Table size="small">
          <TableHead>
            <TableRow sx={{ backgroundColor: '#f5f5f5' }}>
              <TableCell>ID</TableCell>
              <TableCell>Имя</TableCell>
              <TableCell>Email</TableCell>
              <TableCell>Телефон</TableCell>
              <TableCell>Адрес</TableCell>
              <TableCell>Дата регистрации</TableCell>
              <TableCell align="center">Действия</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {users.map(u => (
              <TableRow key={u.id} hover>
                <TableCell>#{u.id}</TableCell>
                <TableCell>{u.name}</TableCell>
                <TableCell>{u.email}</TableCell>
                <TableCell>{u.phone}</TableCell>
                <TableCell sx={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                  {u.address}
                </TableCell>
                <TableCell>{new Date(u.createdAt).toLocaleDateString('ru')}</TableCell>
                <TableCell align="center">
                  <IconButton size="small" onClick={() => openEdit(u)} color="primary">
                    <EditIcon fontSize="small" />
                  </IconButton>
                  <IconButton size="small"
                    onClick={() => navigate(`/orders?userId=${u.id}`)} color="info">
                    <span style={{ fontSize: 12, fontWeight: 600 }}>Заказы</span>
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
            {users.length === 0 && (
              <TableRow>
                <TableCell colSpan={7} align="center" sx={{ py: 4, color: 'text.secondary' }}>
                  Покупатели не найдены
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>

      {/* Add / Edit Dialog */}
      <Dialog open={dialogOpen} onClose={closeDialog} maxWidth="sm" fullWidth>
        <DialogTitle>{editUser ? 'Редактировать покупателя' : 'Добавить покупателя'}</DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: 2 }}>
          <TextField label="Имя"    value={form.name}    onChange={e => setForm(f => ({ ...f, name: e.target.value }))}    fullWidth required />
          <TextField label="Email"  value={form.email}   onChange={e => setForm(f => ({ ...f, email: e.target.value }))}   fullWidth required type="email" />
          <TextField label="Телефон" value={form.phone}   onChange={e => setForm(f => ({ ...f, phone: e.target.value }))}   fullWidth />
          <TextField label="Адрес"  value={form.address} onChange={e => setForm(f => ({ ...f, address: e.target.value }))} fullWidth multiline rows={2} />
        </DialogContent>
        <DialogActions>
          <Button onClick={closeDialog}>Отмена</Button>
          <Button variant="contained" onClick={handleSave} disabled={saveMutation.isPending}>
            {saveMutation.isPending ? 'Сохранение…' : 'Сохранить'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default Customers;
