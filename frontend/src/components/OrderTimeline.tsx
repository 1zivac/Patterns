import React from 'react';
import Box from '@mui/material/Box';
import Typography from '@mui/material/Typography';
import Stepper from '@mui/material/Stepper';
import Step from '@mui/material/Step';
import StepLabel from '@mui/material/StepLabel';
import StepContent from '@mui/material/StepContent';
import Paper from '@mui/material/Paper';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import RadioButtonUncheckedIcon from '@mui/icons-material/RadioButtonUnchecked';
import CancelIcon from '@mui/icons-material/Cancel';
import { Order, OrderStatus } from '../types';

interface Props {
  order: Order;
}

const steps: { status: OrderStatus; label: string; description: string }[] = [
  {
    status: 'NEW',
    label: 'Order Placed',
    description: 'Order has been created and is awaiting payment.',
  },
  {
    status: 'PAID',
    label: 'Payment Received',
    description: 'Payment has been confirmed.',
  },
  {
    status: 'SHIPPED',
    label: 'Shipped',
    description: 'Order has been handed over to the courier.',
  },
  {
    status: 'DELIVERED',
    label: 'Delivered',
    description: 'Order has been delivered to the customer.',
  },
];

const statusOrder: Record<OrderStatus, number> = {
  NEW: 0,
  PAID: 1,
  SHIPPED: 2,
  DELIVERED: 3,
  CANCELLED: -1,
};

const OrderTimeline: React.FC<Props> = ({ order }) => {
  const isCancelled = order.status === 'CANCELLED';
  const activeStep = isCancelled ? -1 : statusOrder[order.status];

  if (isCancelled) {
    return (
      <Paper variant="outlined" sx={{ p: 2 }}>
        <Box display="flex" alignItems="center" gap={1}>
          <CancelIcon color="error" />
          <Typography color="error" fontWeight={600}>
            Order Cancelled
          </Typography>
        </Box>
        <Typography variant="body2" color="text.secondary" mt={1}>
          This order was cancelled on{' '}
          {new Date(order.createdAt).toLocaleDateString()}.
        </Typography>
      </Paper>
    );
  }

  return (
    <Stepper activeStep={activeStep} orientation="vertical">
      {steps.map((step, index) => {
        const isCompleted = index <= activeStep;
        const isCurrent = index === activeStep;
        return (
          <Step key={step.status} completed={isCompleted}>
            <StepLabel
              StepIconComponent={() =>
                isCompleted ? (
                  <CheckCircleIcon
                    color={isCurrent ? 'primary' : 'success'}
                    fontSize="small"
                  />
                ) : (
                  <RadioButtonUncheckedIcon
                    color="disabled"
                    fontSize="small"
                  />
                )
              }
            >
              <Typography
                variant="body2"
                fontWeight={isCurrent ? 700 : 400}
                color={isCurrent ? 'primary' : 'text.primary'}
              >
                {step.label}
              </Typography>
            </StepLabel>
            <StepContent>
              <Typography variant="body2" color="text.secondary">
                {step.description}
              </Typography>
              {isCurrent && (
                <Typography
                  variant="caption"
                  color="text.secondary"
                  display="block"
                  mt={0.5}
                >
                  Updated: {new Date(order.createdAt).toLocaleDateString()}
                </Typography>
              )}
            </StepContent>
          </Step>
        );
      })}
    </Stepper>
  );
};

export default OrderTimeline;
