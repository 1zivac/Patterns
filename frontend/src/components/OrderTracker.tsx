import React from 'react';
import { Box, Stepper, Step, StepLabel, StepContent, Typography, Chip, Paper } from '@mui/material';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import RadioButtonUncheckedIcon from '@mui/icons-material/RadioButtonUnchecked';
import CancelIcon from '@mui/icons-material/Cancel';
import { Order } from '../types';

const STEPS = [
  { key: 'NEW',       label: 'Заказ создан',     description: 'Заказ принят в обработку' },
  { key: 'PAID',      label: 'Оплачен',           description: 'Оплата подтверждена' },
  { key: 'SHIPPED',   label: 'Отправлен',         description: 'Передан в службу доставки' },
  { key: 'DELIVERED', label: 'Доставлен',         description: 'Получен покупателем' },
];

interface Props { order: Order; }

const OrderTracker: React.FC<Props> = ({ order }) => {
  const isCancelled = order.status === 'CANCELLED';
  const currentStep = isCancelled ? -1 : STEPS.findIndex(s => s.key === order.status);

  if (isCancelled) {
    return (
      <Paper sx={{ p: 3, border: '1px solid', borderColor: 'error.light', borderRadius: 2 }}>
        <Box display="flex" alignItems="center" gap={1}>
          <CancelIcon color="error" />
          <Typography variant="h6" color="error.main" fontWeight={600}>Заказ отменён</Typography>
        </Box>
      </Paper>
    );
  }

  return (
    <Box>
      <Stepper activeStep={currentStep} orientation="vertical">
        {STEPS.map((step, index) => {
          const done = index <= currentStep;
          const active = index === currentStep;
          return (
            <Step key={step.key} completed={done && !active}>
              <StepLabel
                StepIconComponent={() => done
                  ? <CheckCircleIcon color="primary" sx={{ fontSize: 28 }} />
                  : <RadioButtonUncheckedIcon color="disabled" sx={{ fontSize: 28 }} />
                }
              >
                <Box display="flex" alignItems="center" gap={1}>
                  <Typography fontWeight={done ? 700 : 400} color={done ? 'text.primary' : 'text.secondary'}>
                    {step.label}
                  </Typography>
                  {active && <Chip label="Текущий статус" size="small" color="primary" />}
                </Box>
              </StepLabel>
              <StepContent>
                <Typography variant="body2" color="text.secondary">{step.description}</Typography>
              </StepContent>
            </Step>
          );
        })}
      </Stepper>
    </Box>
  );
};

export default OrderTracker;
