import { Link } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { Heart, Menu, User } from "lucide-react";
import { useState } from "react";

const Navbar = () => {
  const [isMenuOpen, setIsMenuOpen] = useState(false);

  return (
    <nav className="sticky top-0 z-50 w-full border-b border-border bg-card/95 backdrop-blur supports-[backdrop-filter]:bg-card/60">
      <div className="container mx-auto px-4">
        <div className="flex h-16 items-center justify-between">
          {/* Logo */}
          <Link to="/" className="flex items-center gap-2">
            <Heart className="h-8 w-8 text-primary fill-primary" />
            <span className="text-2xl font-bold bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent">
              PetAdopt
            </span>
          </Link>

          {/* Desktop Navigation */}
          <div className="hidden md:flex items-center gap-6">
            <Link to="/browse" className="text-sm font-medium hover:text-primary transition-smooth">
              Browse Pets
            </Link>
            <Link to="/about" className="text-sm font-medium hover:text-primary transition-smooth">
              About Us
            </Link>
            <Link to="/shelters" className="text-sm font-medium hover:text-primary transition-smooth">
              For Shelters
            </Link>
          </div>

          {/* Auth Buttons */}
          <div className="hidden md:flex items-center gap-3">
            <Button variant="ghost" size="sm" asChild>
              <Link to="/login">
                <User className="h-4 w-4" />
                Sign In
              </Link>
            </Button>
            <Button size="sm" asChild>
              <Link to="/register">Get Started</Link>
            </Button>
          </div>

          {/* Mobile Menu Button */}
          <button
            className="md:hidden p-2 hover:bg-muted rounded-lg transition-smooth"
            onClick={() => setIsMenuOpen(!isMenuOpen)}
          >
            <Menu className="h-6 w-6" />
          </button>
        </div>

        {/* Mobile Menu */}
        {isMenuOpen && (
          <div className="md:hidden py-4 space-y-3 border-t border-border">
            <Link
              to="/browse"
              className="block px-4 py-2 text-sm font-medium hover:bg-muted rounded-lg transition-smooth"
            >
              Browse Pets
            </Link>
            <Link
              to="/about"
              className="block px-4 py-2 text-sm font-medium hover:bg-muted rounded-lg transition-smooth"
            >
              About Us
            </Link>
            <Link
              to="/shelters"
              className="block px-4 py-2 text-sm font-medium hover:bg-muted rounded-lg transition-smooth"
            >
              For Shelters
            </Link>
            <div className="flex flex-col gap-2 px-4 pt-2">
              <Button variant="outline" size="sm" asChild className="w-full">
                <Link to="/login">Sign In</Link>
              </Button>
              <Button size="sm" asChild className="w-full">
                <Link to="/register">Get Started</Link>
              </Button>
            </div>
          </div>
        )}
      </div>
    </nav>
  );
};

export default Navbar;
