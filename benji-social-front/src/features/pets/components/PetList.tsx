"use client";

import Box from "@mui/material/Box";
import Grid from "@mui/material/Grid";
import Typography from "@mui/material/Typography";
import Alert from "@mui/material/Alert";
import Skeleton from "@mui/material/Skeleton";
import Button from "@mui/material/Button";
import AddPhotoAlternateOutlinedIcon from "@mui/icons-material/AddPhotoAlternateOutlined";
import { ROUTES } from "@/config/navigation";
import { usePets } from "../hooks/use-pets";
import { getPetApiErrorMessage } from "../lib/pet-errors";
import type { PetSummaryDto } from "../types/pet.types";
import PetCard from "./PetCard";

interface PetListProps {
  /** Pets to render; when omitted, fetched via the hook. */
  pets?: PetSummaryDto[];
  isLoading?: boolean;
  error?: unknown;
  /** Opens the create-pet dialog. */
  onCreate?: () => void;
}

/** Grid of pet summary cards with loading/error/empty states. */
export default function PetList({ pets, isLoading, error, onCreate }: PetListProps) {
  const query = usePets();
  const items = pets ?? query.data ?? [];
  const loading = isLoading ?? query.isLoading;
  const fetchError = error ?? query.error;

  if (loading) {
    return (
      <Grid container spacing={2}>
        {[0, 1, 2].map((i) => (
          <Grid key={i} size={{ xs: 12, sm: 6, md: 4 }}>
            <Skeleton variant="rounded" height={120} />
          </Grid>
        ))}
      </Grid>
    );
  }

  if (fetchError) {
    return <Alert severity="error">{getPetApiErrorMessage(fetchError)}</Alert>;
  }

  if (items.length === 0) {
    return (
      <Box sx={{ textAlign: "center", py: 8 }}>
        <Typography variant="h6" sx={{ mb: 1 }}>
          هنوز حیوانی ثبت نکرده‌اید
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          با افزودن اولین حیوان خانگی، پروفایل کاملی از او بسازید.
        </Typography>
        {onCreate ? (
          <Button
            variant="contained"
            startIcon={<AddPhotoAlternateOutlinedIcon />}
            onClick={onCreate}
          >
            افزودن حیوان خانگی
          </Button>
        ) : null}
      </Box>
    );
  }

  return (
    <Grid container spacing={2}>
      {items.map((pet) => (
        <Grid key={pet.id} size={{ xs: 12, sm: 6, md: 4 }}>
          <PetCard pet={pet} href={`${ROUTES.pets}/${pet.id}`} />
        </Grid>
      ))}
    </Grid>
  );
}