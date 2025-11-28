import { Link } from "react-router-dom";
import { Badge } from "@/components/ui/badge";
import { Card } from "@/components/ui/card";
import { MapPin, Heart } from "lucide-react";
import { Button } from "@/components/ui/button";

interface PetCardProps {
  id: string;
  name: string;
  breed: string;
  age: string;
  gender: string;
  location: string;
  image: string;
  status: "available" | "pending" | "adopted";
}

const PetCard = ({ id, name, breed, age, gender, location, image, status }: PetCardProps) => {
  const statusColors = {
    available: "bg-accent text-accent-foreground",
    pending: "bg-secondary text-secondary-foreground",
    adopted: "bg-muted text-muted-foreground",
  };

  return (
    <Card className="group overflow-hidden border-0 shadow-card hover:shadow-lg transition-smooth">
      <Link to={`/pets/${id}`} className="block">
        <div className="relative aspect-square overflow-hidden">
          <img
            src={image}
            alt={name}
            className="h-full w-full object-cover transition-transform duration-500 group-hover:scale-110"
          />
          <div className="absolute top-3 right-3 flex flex-col gap-2">
            <Badge className={statusColors[status]}>
              {status === "available" ? "Available" : status === "pending" ? "Pending" : "Adopted"}
            </Badge>
          </div>
          <button
            className="absolute top-3 left-3 p-2 bg-card/90 backdrop-blur rounded-full hover:bg-card transition-smooth"
            onClick={(e) => {
              e.preventDefault();
              // TODO: Add to favorites
            }}
          >
            <Heart className="h-4 w-4 text-foreground" />
          </button>
        </div>
      </Link>

      <div className="p-5 space-y-3">
        <div>
          <Link to={`/pets/${id}`}>
            <h3 className="text-xl font-semibold text-foreground group-hover:text-primary transition-smooth">
              {name}
            </h3>
          </Link>
          <p className="text-sm text-muted-foreground mt-1">
            {breed} • {age} • {gender}
          </p>
        </div>

        <div className="flex items-center gap-2 text-sm text-muted-foreground">
          <MapPin className="h-4 w-4" />
          <span>{location}</span>
        </div>

        <Button asChild className="w-full">
          <Link to={`/pets/${id}`}>View Details</Link>
        </Button>
      </div>
    </Card>
  );
};

export default PetCard;
