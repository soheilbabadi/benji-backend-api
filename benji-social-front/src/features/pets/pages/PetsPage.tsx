"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Typography from "@mui/material/Typography";
import FormControlLabel from "@mui/material/FormControlLabel";
import Switch from "@mui/material/Switch";
import AddPhotoAlternateOutlinedIcon from "@mui/icons-material/AddPhotoAlternateOutlined";
import { usePets } from "../hooks/use-pets";
import PetList from "../components/PetList";
import CreatePetDialog from "../components/CreatePetDialog";

/** "My Pets" dashboard page: list of the owner's pets with a create action. */
export default function PetsPage() {
  const [includeArchived, setIncludeArchived] = useState(false);
  const [createOpen, setCreateOpen] = useState(false);
  const { data: pets, isLoading, error } = usePets(includeArchived);

  return (
    <Box>
      <Box sx={{ display: "flex", alignItems: "center", justifyContent: "space-between", mb: 3, flexWrap: "wrap", gap: 2 }}>
        <Box>
          <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 0.5 }}>
            حیوانات من
          </Typography>
          <Typography variant="body2" color="text.secondary">
            پروفایل حیوانات خانگی خود را مدیریت کنید.
          </Typography>
        </Box>
        <Box sx={{ display: "flex", alignItems: "center", gap: 2 }}>
          <FormControlLabel
            control={
              <Switch
                checked={includeArchived}
                onChange={(e) => setIncludeArchived(e.target.checked)}
              />
            }
            label="نمایش بایگانی‌شده‌ها"
          />
          <Button
            variant="contained"
            startIcon={<AddPhotoAlternateOutlinedIcon />}
            onClick={() => setCreateOpen(true)}
          >
            افزودن حیوان
          </Button>
        </Box>
      </Box>

      <PetList
        pets={pets}
        isLoading={isLoading}
        error={error}
        onCreate={() => setCreateOpen(true)}
      />

      <CreatePetDialog open={createOpen} onClose={() => setCreateOpen(false)} />
    </Box>
  );
}