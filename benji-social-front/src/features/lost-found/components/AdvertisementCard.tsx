"use client";

import Card from "@mui/material/Card";
import CardActionArea from "@mui/material/CardActionArea";
import CardContent from "@mui/material/CardContent";
import Box from "@mui/material/Box";
import Chip from "@mui/material/Chip";
import Typography from "@mui/material/Typography";
import LocationOnOutlinedIcon from "@mui/icons-material/LocationOnOutlined";
import CalendarTodayOutlinedIcon from "@mui/icons-material/CalendarTodayOutlined";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import type { PublicAdvertisementDto } from "../types/advertisement.types";
import {
  ADVERTISEMENT_STATUS_CHIP_COLORS,
  ADVERTISEMENT_STATUS_LABELS,
  ADVERTISEMENT_TYPE_LABELS,
  SPECIES_LABELS,
  formatDate,
  formatLocation,
} from "../lib/format";
import { primaryImageId } from "../lib/advertisement-images";
import AdvertisementImage from "./AdvertisementImage";

interface AdvertisementCardProps {
  advertisement: PublicAdvertisementDto;
  /** Show the lifecycle status chip. Public listings only contain PUBLISHED ads. */
  showStatus?: boolean;
}

/** Public advertisement summary card linking to the advertisement detail page. */
export default function AdvertisementCard({
  advertisement,
  showStatus = false,
}: AdvertisementCardProps) {
  const title =
    advertisement.animalName ||
    `${SPECIES_LABELS[advertisement.species]} ${ADVERTISEMENT_TYPE_LABELS[advertisement.advertisementType]}`;
  const imageId = primaryImageId(advertisement.images);
  const location = formatLocation(advertisement.city, advertisement.area);
  const isLost = advertisement.advertisementType === "LOST";

  return (
    <Card elevation={0} sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2, height: "100%" }}>
      <CardActionArea
        component={AppLink}
        href={ROUTES.lostFoundDetail(advertisement.publicId)}
        sx={{ height: "100%", display: "flex", flexDirection: "column", alignItems: "stretch", justifyContent: "flex-start" }}
      >
        <AdvertisementImage
          publicId={advertisement.publicId}
          imageId={imageId}
          alt={`تصویر ${title}`}
          height={200}
        />
        <CardContent sx={{ p: 2.5, flex: 1 }}>
          <Box sx={{ display: "flex", gap: 1, flexWrap: "wrap", mb: 1.5 }}>
            <Chip
              label={ADVERTISEMENT_TYPE_LABELS[advertisement.advertisementType]}
              size="small"
              color={isLost ? "error" : "warning"}
              variant="outlined"
            />
            <Chip
              label={SPECIES_LABELS[advertisement.species]}
              size="small"
              variant="outlined"
            />
            {showStatus ? (
              <Chip
                label={ADVERTISEMENT_STATUS_LABELS[advertisement.status]}
                size="small"
                color={ADVERTISEMENT_STATUS_CHIP_COLORS[advertisement.status]}
                variant="outlined"
              />
            ) : null}
          </Box>

          <Typography variant="h6" component="h3" sx={{ fontWeight: 700, mb: 1 }} noWrap>
            {title}
          </Typography>

          <Box sx={{ display: "flex", alignItems: "center", gap: 0.5, mb: 0.5 }}>
            <LocationOnOutlinedIcon fontSize="small" color="action" aria-hidden="true" />
            <Typography variant="body2" color="text.secondary" noWrap>
              {location}
            </Typography>
          </Box>
          <Box sx={{ display: "flex", alignItems: "center", gap: 0.5, mb: 1.5 }}>
            <CalendarTodayOutlinedIcon fontSize="small" color="action" aria-hidden="true" />
            <Typography variant="body2" color="text.secondary">
              {isLost ? "تاریخ گم‌شدن" : "تاریخ پیدا شدن"}: {formatDate(advertisement.incidentAt)}
            </Typography>
          </Box>

          <Typography
            variant="body2"
            color="text.secondary"
            sx={{
              display: "-webkit-box",
              WebkitLineClamp: 2,
              WebkitBoxOrient: "vertical",
              overflow: "hidden",
            }}
          >
            {advertisement.description}
          </Typography>
        </CardContent>
      </CardActionArea>
    </Card>
  );
}
