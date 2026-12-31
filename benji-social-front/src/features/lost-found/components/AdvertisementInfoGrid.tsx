import Grid from "@mui/material/Grid";
import Typography from "@mui/material/Typography";
import type { AdvertisementInfoItem } from "../lib/advertisement-view";

interface AdvertisementInfoGridProps {
  items: AdvertisementInfoItem[];
}

/** Renders non-empty label/value advertisement fields in a responsive grid. */
export default function AdvertisementInfoGrid({ items }: AdvertisementInfoGridProps) {
  const visible = items.filter(
    (item): item is AdvertisementInfoItem & { value: string } =>
      item.value != null && item.value.trim() !== "",
  );

  if (visible.length === 0) {
    return null;
  }

  return (
    <Grid container spacing={2}>
      {visible.map((item) => (
        <Grid key={item.label} size={{ xs: 12, sm: 6, md: 4 }}>
          <Typography variant="caption" color="text.secondary" sx={{ display: "block" }}>
            {item.label}
          </Typography>
          <Typography variant="body2" sx={{ whiteSpace: "pre-line" }}>
            {item.value}
          </Typography>
        </Grid>
      ))}
    </Grid>
  );
}
