"use client";

import Card from "@mui/material/Card";
import CardActionArea from "@mui/material/CardActionArea";
import CardContent from "@mui/material/CardContent";
import Box from "@mui/material/Box";
import Chip from "@mui/material/Chip";
import IconButton from "@mui/material/IconButton";
import Typography from "@mui/material/Typography";
import CollectionsOutlinedIcon from "@mui/icons-material/CollectionsOutlined";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import type { PetSummaryDto } from "../types/pet.types";
import { SPECIES_LABELS, STATUS_LABELS } from "../lib/pet-format";
import PetPhoto from "./PetPhoto";

const STATUS_CHIP_COLORS: Record<string, "success" | "warning" | "error" | "default"> = {
  ACTIVE: "success",
  LOST: "error",
  FOUND: "warning",
  REHOMED: "default",
  ARCHIVED: "default",
  DECEASED: "default",
};

interface PetCardProps {
  pet: PetSummaryDto;
  href: string;
}

/** Summary card for the "My Pets" list; links to the pet detail page. */
export default function PetCard({ pet, href }: PetCardProps) {
  return (
    <Card elevation={0} sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2 }}>
      <CardActionArea component={AppLink} href={href}>
        <CardContent sx={{ p: 2.5, display: "flex", alignItems: "center", gap: 2 }}>
          <PetPhoto petId={pet.id} hasPhoto={pet.hasPhoto} size={56} />
          <Box sx={{ minWidth: 0, flex: 1 }}>
            <Typography variant="subtitle1" sx={{ fontWeight: 700 }} noWrap>
              {pet.name}
            </Typography>
            <Typography variant="body2" color="text.secondary" noWrap>
              {SPECIES_LABELS[pet.species]}
              {pet.breedName ? ` — ${pet.breedName}` : ""}
              {pet.city ? ` — ${pet.city}` : ""}
            </Typography>
            <Chip
              label={STATUS_LABELS[pet.status]}
              size="small"
              color={STATUS_CHIP_COLORS[pet.status] ?? "default"}
              variant="outlined"
              sx={{ mt: 1 }}
            />
          </Box>
          <IconButton
            component={AppLink}
            href={`${ROUTES.pets}/${pet.id}/albums`}
            aria-label={`آلبوم‌های ${pet.name}`}
            onClick={(event) => event.stopPropagation()}
          >
            <CollectionsOutlinedIcon />
          </IconButton>
        </CardContent>
      </CardActionArea>
    </Card>
  );
}