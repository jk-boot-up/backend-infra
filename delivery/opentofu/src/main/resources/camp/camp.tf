terraform {
  required_providers {
    local = {
      source  = "hashicorp/local"
      version = "~> 2.5"
    }
  }
}

variable "tents" {
  description = "How many tents the camp needs."
  type        = number
  default     = 3

  validation {
    condition     = var.tents >= 1 && var.tents <= 20
    error_message = "The field has room for 1 to 20 tents."
  }
}

# In this small lab, a tent is a file in the folder "field". With another provider, it would be a server in a cloud.
resource "local_file" "tent" {
  count    = var.tents
  filename = "${path.module}/field/${terraform.workspace}/tent-${count.index + 1}.txt"
  content  = "a tent for 4 children\n"
}

# The kitchen has to know how many plates it needs, so it is built after the tents.
resource "local_file" "kitchen" {
  filename = "${path.module}/field/${terraform.workspace}/kitchen.txt"
  content  = "plates: ${length(local_file.tent) * 4}\n"
}

output "plates" {
  value = length(local_file.tent) * 4
}
