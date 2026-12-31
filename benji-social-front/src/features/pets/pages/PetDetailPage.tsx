"use client";

import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import ArrowForwardIcon from "@mui/icons-material/ArrowForward";
import { ROUTES } from "@/config/navigation";
import AppLink from "@/components/Link";
import PetProfileView from "../components/PetProfileView";

interface PetDetailPageProps {
  petId: string;
}

/** Single-pet dashboard page: full profile plus lifecycle actions. */
export default function PetDetailPage({ petId }: PetDetailPageProps) {
  return (
    <Box>
      <Box sx={{ mb: 3 }}>
        <Button
          component={AppLink}
          href={ROUTES.pets}
          startIcon={<ArrowForwardIcon />}
          color="inherit"
          size="small"
        >
          بازگشت به حیوانات من
        </Button>
      </Box>
      <PetProfileView petId={petId} />
    </Box>
  );
}