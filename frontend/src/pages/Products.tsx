import React, { useState } from 'react';
import {
  Box, Button, Card, CardContent, Dialog, DialogActions, DialogContent,
  DialogTitle, Grid, IconButton, TextField, Typography, Avatar,
  CircularProgress, Chip, Select, MenuItem, FormControl, InputLabel, Alert,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSelector } from 'react-redux';
import {
  getAllProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  uploadProductImage,
} from '../services/api';
import { Product } from '../types';
import type { RootState } from '../store';

const CATEGORIES = ['Электроника', 'Компьютеры', 'Аудио', 'Одежда', 'Бытовая техника', 'Игрушки', 'Другое'];

const emptyProduct = { name: '', description: '', price: 0, stockQuantity: 0, category: '', imageUrl: '' };

const Products: React.FC = () => {
  const qc = useQueryClient();
  const { currentUser } = useSelector((state: RootState) => state.auth);
  const isAdmin = currentUser?.role === 'ADMIN';
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editProduct, setEditProduct] = useState<Product | null>(null);
  const [form, setForm] = useState(emptyProduct);
  const [uploading, setUploading] = useState(false);
  const [uploadError, setUploadError] = useState<string | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data: products = [], isLoading } = useQuery({
    queryKey: ['products'],
    queryFn: getAllProducts,
  });

  const saveMutation = useMutation({
    mutationFn: (p: typeof emptyProduct) =>
      editProduct ? updateProduct(editProduct.id, p) : createProduct(p),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['products'] });
      closeDialog();
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => deleteProduct(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['products'] });
      setDeleteId(null);
    },
  });

  const openNew = () => {
    setEditProduct(null);
    setForm(emptyProduct);
    setDialogOpen(true);
  };

  const openEdit = (p: Product) => {
    setEditProduct(p);
    setForm({
      name: p.name,
      description: p.description,
      price: p.price,
      stockQuantity: p.stockQuantity,
      category: p.category,
      imageUrl: p.imageUrl || '',
    });
    setDialogOpen(true);
  };

  const closeDialog = () => {
    setDialogOpen(false);
    setEditProduct(null);
  };

  const handleImageUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    setUploadError(null);
    try {
      const { url } = await uploadProductImage(file);
      setForm(f => ({ ...f, imageUrl: url }));
    } catch (err: any) {
      setUploadError(err?.message || 'Ошибка загрузки файла');
    } finally {
      setUploading(false);
    }
  };

  if (isLoading) {
    return (
      <Box display="flex" justifyContent="center" mt={4}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h5" fontWeight={700}>Товары</Typography>
        {isAdmin && (
          <Button variant="contained" startIcon={<AddIcon />} onClick={openNew}>
            Добавить товар
          </Button>
        )}
      </Box>

      <Grid container spacing={2}>
        {products.map((p: Product) => (
          <Grid item xs={12} sm={6} md={4} lg={3} key={p.id}>
            <Card
              sx={{
                height: '100%',
                display: 'flex',
                flexDirection: 'column',
                '&:hover': { transform: 'translateY(-2px)', boxShadow: 4 },
                transition: 'all 0.2s',
              }}
            >
              <Box
                sx={{
                  height: 160,
                  bgcolor: 'action.hover',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  borderRadius: '12px 12px 0 0',
                  overflow: 'hidden',
                }}
              >
                {p.imageUrl ? (
                  <img
                    src={p.imageUrl}
                    alt={p.name}
                    style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                  />
                ) : (
                  <Avatar sx={{ width: 64, height: 64, bgcolor: 'primary.main', fontSize: 28 }}>
                    {p.name.charAt(0)}
                  </Avatar>
                )}
              </Box>
              <CardContent sx={{ flexGrow: 1 }}>
                <Typography fontWeight={600} noWrap>{p.name}</Typography>
                <Chip label={p.category || 'Без категории'} size="small" sx={{ my: 0.5 }} />
                <Typography variant="h6" color="primary.main" fontWeight={700}>
                  {p.price.toLocaleString('ru')} ₽
                </Typography>
                <Typography variant="caption" color="text.secondary">
                  В наличии: {p.stockQuantity} шт.
                </Typography>
              </CardContent>
              {isAdmin && (
                <Box sx={{ px: 2, pb: 2, display: 'flex', gap: 1 }}>
                  <IconButton size="small" color="primary" onClick={() => openEdit(p)}>
                    <EditIcon />
                  </IconButton>
                  <IconButton size="small" color="error" onClick={() => setDeleteId(p.id)}>
                    <DeleteIcon />
                  </IconButton>
                </Box>
              )}
            </Card>
          </Grid>
        ))}

        {products.length === 0 && (
          <Grid item xs={12}>
            <Typography color="text.secondary" textAlign="center" py={4}>
              Нет товаров. Добавьте первый товар.
            </Typography>
          </Grid>
        )}
      </Grid>

      {/* Add/Edit Dialog */}
      <Dialog open={dialogOpen} onClose={closeDialog} maxWidth="sm" fullWidth>
        <DialogTitle>{editProduct ? 'Редактировать товар' : 'Добавить товар'}</DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: '16px !important' }}>
          {/* Image upload */}
          <Box
            sx={{
              textAlign: 'center',
              border: '2px dashed',
              borderColor: 'divider',
              borderRadius: 2,
              p: 2,
            }}
          >
            {form.imageUrl ? (
              <img
                src={form.imageUrl}
                alt="preview"
                style={{ maxHeight: 120, maxWidth: '100%', borderRadius: 8, marginBottom: 8 }}
              />
            ) : (
              <Avatar sx={{ width: 80, height: 80, mx: 'auto', mb: 1, bgcolor: 'action.hover', fontSize: 32 }}>
                📷
              </Avatar>
            )}
            <Button
              component="label"
              variant="outlined"
              startIcon={uploading ? <CircularProgress size={16} /> : <CloudUploadIcon />}
              disabled={uploading}
              size="small"
            >
              {uploading ? 'Загрузка...' : 'Загрузить фото'}
              <input type="file" accept="image/*" hidden onChange={handleImageUpload} />
            </Button>
            {uploadError && <Alert severity="error" sx={{ mt: 1 }}>{uploadError}</Alert>}
          </Box>

          <TextField
            label="Название"
            value={form.name}
            onChange={e => setForm(f => ({ ...f, name: e.target.value }))}
            fullWidth
            required
          />
          <TextField
            label="Описание"
            value={form.description}
            onChange={e => setForm(f => ({ ...f, description: e.target.value }))}
            fullWidth
            multiline
            rows={2}
          />
          <Box display="flex" gap={2}>
            <TextField
              label="Цена (₽)"
              type="number"
              value={form.price}
              onChange={e => setForm(f => ({ ...f, price: Number(e.target.value) }))}
              fullWidth
              inputProps={{ min: 0, step: 0.01 }}
            />
            <TextField
              label="На складе"
              type="number"
              value={form.stockQuantity}
              onChange={e => setForm(f => ({ ...f, stockQuantity: Number(e.target.value) }))}
              fullWidth
              inputProps={{ min: 0 }}
            />
          </Box>
          <FormControl fullWidth>
            <InputLabel>Категория</InputLabel>
            <Select
              value={form.category}
              label="Категория"
              onChange={e => setForm(f => ({ ...f, category: e.target.value }))}
            >
              {CATEGORIES.map(c => (
                <MenuItem key={c} value={c}>{c}</MenuItem>
              ))}
            </Select>
          </FormControl>
        </DialogContent>
        <DialogActions>
          <Button onClick={closeDialog}>Отмена</Button>
          <Button
            variant="contained"
            onClick={() => saveMutation.mutate(form)}
            disabled={saveMutation.isPending || !form.name.trim()}
          >
            {saveMutation.isPending ? 'Сохранение...' : 'Сохранить'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Delete confirm */}
      <Dialog open={deleteId !== null} onClose={() => setDeleteId(null)}>
        <DialogTitle>Удалить товар?</DialogTitle>
        <DialogContent>
          <Typography>Это действие нельзя отменить.</Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteId(null)}>Отмена</Button>
          <Button
            color="error"
            variant="contained"
            onClick={() => deleteId !== null && deleteMutation.mutate(deleteId)}
            disabled={deleteMutation.isPending}
          >
            {deleteMutation.isPending ? 'Удаление...' : 'Удалить'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default Products;
